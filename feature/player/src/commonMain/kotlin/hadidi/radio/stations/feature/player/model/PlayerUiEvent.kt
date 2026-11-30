package hadidi.radio.stations.feature.player.model

internal sealed interface PlayerUiEvent {

    data object TogglePlayback : PlayerUiEvent

    data object Close : PlayerUiEvent

    data object SkipBackward : PlayerUiEvent

    data object SkipForward : PlayerUiEvent

    data class SeekTo(val fraction: Float) : PlayerUiEvent
}
