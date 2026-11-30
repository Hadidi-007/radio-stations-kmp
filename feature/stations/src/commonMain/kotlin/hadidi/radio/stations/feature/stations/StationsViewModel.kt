package hadidi.radio.stations.feature.stations

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.usecase.GetBrandsUseCase
import hadidi.radio.stations.core.domain.usecase.ObservePlaybackUseCase
import hadidi.radio.stations.core.domain.usecase.PlayOrPauseUseCase
import hadidi.radio.stations.feature.stations.model.StationsUiEvent
import hadidi.radio.stations.feature.stations.model.StationsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class StationsViewModel(
    private val getBrandsUseCase: GetBrandsUseCase,
    private val playOrPauseUseCase: PlayOrPauseUseCase,
    observePlaybackUseCase: ObservePlaybackUseCase,
    stationsUiStateMapper: StationsUiStateMapper,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val catalog = MutableStateFlow<StationsCatalog>(StationsCatalog.Loading)

    /** Survives the death of the process, like the scroll position the screen restores. */
    private val expandedSectionIds = savedStateHandle.getStateFlow(KEY_EXPANDED_SECTIONS, emptyList<String>())

    val state: StateFlow<StationsUiState> =
        combine(catalog, observePlaybackUseCase(), expandedSectionIds) { catalog, playback, expandedIds ->
            stationsUiStateMapper.map(catalog, playback, expandedIds.toSet())
        }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = stationsUiStateMapper.map(
                    catalog = StationsCatalog.Loading,
                    playback = Playback.Idle,
                    expandedSectionIds = emptySet(),
                ),
            )

    init {
        loadBrands(forceRefresh = false)
    }

    fun onEvent(event: StationsUiEvent) {
        when (event) {
            StationsUiEvent.Retry -> retry()
            StationsUiEvent.Refresh -> refresh()
            is StationsUiEvent.StationClicked -> play(event.stationId)
            is StationsUiEvent.SectionExpansionToggled -> toggleSection(event.sectionId)
        }
    }

    private fun retry() {
        catalog.value = StationsCatalog.Loading
        loadBrands(forceRefresh = false)
    }

    private fun refresh() {
        val current = catalog.value.loadedOrNull() ?: return
        if (current.isRefreshing) return
        catalog.value = current.copy(isRefreshing = true)
        loadBrands(forceRefresh = true)
    }

    private fun loadBrands(forceRefresh: Boolean) {
        viewModelScope.launch {
            getBrandsUseCase(forceRefresh)
                .onSuccess { brands -> catalog.value = StationsCatalog.Loaded(brands = brands, isRefreshing = false) }
                .onFailure { error ->
                    logger.w(error) { "Stations could not be loaded (forceRefresh=$forceRefresh)" }
                    // A failed refresh keeps the stations already shown; a failed first load shows the error.
                    catalog.update { current ->
                        current.loadedOrNull()?.copy(isRefreshing = false) ?: StationsCatalog.Failed
                    }
                }
        }
    }

    private fun play(stationId: String) {
        val station = catalog.value.loadedOrNull()?.findStation(stationId) ?: return
        viewModelScope.launch {
            playOrPauseUseCase(station).onFailure { error -> logger.w(error) { "Could not play ${station.id.value}" } }
        }
    }

    private fun toggleSection(sectionId: String) {
        val ids = expandedSectionIds.value
        savedStateHandle[KEY_EXPANDED_SECTIONS] = ArrayList(if (sectionId in ids) ids - sectionId else ids + sectionId)
    }
}

private const val STOP_TIMEOUT_MILLIS = 5_000L
private const val KEY_EXPANDED_SECTIONS = "expandedSectionIds"
private val logger = Logger.withTag("StationsViewModel")
