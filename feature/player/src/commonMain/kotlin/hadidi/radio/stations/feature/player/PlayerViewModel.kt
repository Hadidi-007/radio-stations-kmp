package hadidi.radio.stations.feature.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.model.SEEK_STEP
import hadidi.radio.stations.core.domain.usecase.ObservePlaybackUseCase
import hadidi.radio.stations.core.domain.usecase.SeekByUseCase
import hadidi.radio.stations.core.domain.usecase.SeekToUseCase
import hadidi.radio.stations.core.domain.usecase.StopPlaybackUseCase
import hadidi.radio.stations.core.domain.usecase.TogglePlaybackUseCase
import hadidi.radio.stations.feature.player.model.PlayerUiEvent
import hadidi.radio.stations.feature.player.model.PlayerUiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToLong
import kotlin.time.Duration.Companion.milliseconds

internal class PlayerViewModel(
    private val observePlaybackUseCase: ObservePlaybackUseCase,
    private val togglePlaybackUseCase: TogglePlaybackUseCase,
    private val stopPlaybackUseCase: StopPlaybackUseCase,
    private val seekByUseCase: SeekByUseCase,
    private val seekToUseCase: SeekToUseCase,
    playerUiStateMapper: PlayerUiStateMapper,
) : ViewModel() {

    val state: StateFlow<PlayerUiState> = observePlaybackUseCase()
        .map(playerUiStateMapper::map)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = PlayerUiState(nowPlaying = null),
        )

    fun onEvent(event: PlayerUiEvent) {
        viewModelScope.launch {
            val result = when (event) {
                PlayerUiEvent.TogglePlayback -> togglePlaybackUseCase()
                PlayerUiEvent.Close -> stopPlaybackUseCase()
                PlayerUiEvent.SkipBackward -> seekByUseCase(-SEEK_STEP)
                PlayerUiEvent.SkipForward -> seekByUseCase(SEEK_STEP)
                is PlayerUiEvent.SeekTo -> seekToFraction(event.fraction)
            }
            result.onFailure { error -> logger.w(error) { "Player command $event failed" } }
        }
    }

    private suspend fun seekToFraction(fraction: Float): Result<Unit> {
        val duration = (observePlaybackUseCase().first() as? Playback.Active)?.progress?.duration
            ?: return Result.success(Unit)
        // Rounded to the millisecond, the player precision: a Float fraction carries noise beyond it.
        return seekToUseCase((duration.inWholeMilliseconds * fraction.coerceIn(0f, 1f)).roundToLong().milliseconds)
    }
}

private const val STOP_TIMEOUT_MILLIS = 5_000L
private val logger = Logger.withTag("PlayerViewModel")
