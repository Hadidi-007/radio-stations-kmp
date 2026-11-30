package hadidi.radio.stations.feature.replays.model

internal sealed interface ReplaysUiEvent {

    data class ChannelSelected(val brandId: String) : ReplaysUiEvent

    data class EpisodeClicked(val episodeId: String) : ReplaysUiEvent

    data object Retry : ReplaysUiEvent

    data object Refresh : ReplaysUiEvent
}
