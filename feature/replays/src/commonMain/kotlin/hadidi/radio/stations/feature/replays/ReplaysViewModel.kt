package hadidi.radio.stations.feature.replays

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.usecase.GetLatestEpisodesUseCase
import hadidi.radio.stations.core.domain.usecase.ObservePlaybackUseCase
import hadidi.radio.stations.core.domain.usecase.ObserveResumePointsUseCase
import hadidi.radio.stations.core.domain.usecase.PlayOrPauseUseCase
import hadidi.radio.stations.feature.replays.model.ReplaysUiEvent
import hadidi.radio.stations.feature.replays.model.ReplaysUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class ReplaysViewModel(
    private val getLatestEpisodesUseCase: GetLatestEpisodesUseCase,
    private val playOrPauseUseCase: PlayOrPauseUseCase,
    observePlaybackUseCase: ObservePlaybackUseCase,
    observeResumePointsUseCase: ObserveResumePointsUseCase,
    replaysUiStateMapper: ReplaysUiStateMapper,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    /** Saved by name, so that it survives the death of the process. */
    private val selectedChannelName = savedStateHandle.getStateFlow(
        KEY_SELECTED_CHANNEL,
        ReplayChannel.entries.first().name,
    )

    private val selectedChannel: ReplayChannel
        get() = ReplayChannel.entries.firstOrNull { channel -> channel.name == selectedChannelName.value }
            ?: ReplayChannel.entries.first()

    private val catalog = MutableStateFlow<EpisodesCatalog>(EpisodesCatalog.Loading)

    /** Switching channel cancels the request of the previous one: its late answer must not win. */
    private var loading: Job? = null

    private val resumePoints = observeResumePointsUseCase()

    val state: StateFlow<ReplaysUiState> =
        combine(
            selectedChannelName.map { selectedChannel },
            catalog,
            observePlaybackUseCase(),
            resumePoints,
            replaysUiStateMapper::map,
        )
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = replaysUiStateMapper.map(
                    selectedChannel = selectedChannel,
                    catalog = EpisodesCatalog.Loading,
                    playback = Playback.Idle,
                    resumePoints = emptyMap(),
                ),
            )

    init {
        loadEpisodes(forceRefresh = false)
    }

    fun onEvent(event: ReplaysUiEvent) {
        when (event) {
            is ReplaysUiEvent.ChannelSelected -> selectChannel(event.brandId)

            is ReplaysUiEvent.EpisodeClicked -> play(event.episodeId)

            ReplaysUiEvent.Retry -> {
                catalog.value = EpisodesCatalog.Loading
                loadEpisodes(forceRefresh = false)
            }

            ReplaysUiEvent.Refresh -> refresh()
        }
    }

    private fun selectChannel(brandId: String) {
        val channel = ReplayChannel.entries.firstOrNull { it.brandId.value == brandId } ?: return
        if (channel == selectedChannel) return
        savedStateHandle[KEY_SELECTED_CHANNEL] = channel.name
        catalog.value = EpisodesCatalog.Loading
        loadEpisodes(forceRefresh = false)
    }

    private fun refresh() {
        val current = catalog.value.loadedOrNull() ?: return
        if (current.isRefreshing) return
        catalog.value = current.copy(isRefreshing = true)
        loadEpisodes(forceRefresh = true)
    }

    private fun loadEpisodes(forceRefresh: Boolean) {
        loading?.cancel()
        loading = viewModelScope.launch {
            getLatestEpisodesUseCase(selectedChannel.brandId, forceRefresh)
                .onSuccess { episodes ->
                    catalog.value = EpisodesCatalog.Loaded(
                        episodes = episodes,
                        isRefreshing = false,
                    )
                }
                .onFailure { error ->
                    logger.w(error) { "Episodes of ${selectedChannel.brandId.value} could not be loaded" }
                    // A failed refresh keeps the episodes already shown; a failed first load shows the error.
                    catalog.update { current ->
                        current.loadedOrNull()?.copy(isRefreshing = false) ?: EpisodesCatalog.Failed
                    }
                }
        }
    }

    private fun play(episodeId: String) {
        val episode = catalog.value.loadedOrNull()?.findEpisode(episodeId) ?: return
        viewModelScope.launch {
            playOrPauseUseCase(episode).onFailure { error -> logger.w(error) { "Could not play ${episode.id.value}" } }
        }
    }
}

private const val STOP_TIMEOUT_MILLIS = 5_000L
private const val KEY_SELECTED_CHANNEL = "selectedChannel"
private val logger = Logger.withTag("ReplaysViewModel")
