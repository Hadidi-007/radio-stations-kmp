package hadidi.radio.stations.feature.player.model

import hadidi.radio.stations.core.designsystem.components.PlaybackVisual
import hadidi.radio.stations.core.designsystem.components.isOnAir
import hadidi.radio.stations.core.ui.ArtworkUiModel

internal data class PlayerUiState(val nowPlaying: NowPlayingUiModel?)

internal data class NowPlayingUiModel(
    val title: String,
    val subtitle: String?,
    val artwork: ArtworkUiModel,
    val playback: PlaybackVisual,
    /** `null` for a live stream: no position, no seeking. */
    val progress: ProgressUiModel?,
) {
    val isOnAir: Boolean = playback.isOnAir
}

internal data class ProgressUiModel(
    val fraction: Float,
    val elapsedLabel: String,
    val remainingLabel: String,
    /** Rounded up, for the screen reader: a clock label such as "4:05" reads as a time of day. */
    val remainingMinutes: Int,
)
