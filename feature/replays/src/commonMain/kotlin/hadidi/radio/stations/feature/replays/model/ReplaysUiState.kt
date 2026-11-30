package hadidi.radio.stations.feature.replays.model

import hadidi.radio.stations.core.designsystem.components.PlaybackVisual
import hadidi.radio.stations.core.ui.ArtworkUiModel
import kotlinx.collections.immutable.ImmutableList

internal data class ReplaysUiState(val channels: ImmutableList<ReplayChannelUiModel>, val episodes: EpisodeListUiState)

internal data class ReplayChannelUiModel(val brandId: String, val title: String, val isSelected: Boolean)

internal sealed interface EpisodeListUiState {

    data object Loading : EpisodeListUiState

    data object Error : EpisodeListUiState

    data object Empty : EpisodeListUiState

    data class Content(val episodes: ImmutableList<EpisodeUiModel>, val isRefreshing: Boolean) : EpisodeListUiState
}

internal data class EpisodeUiModel(
    val id: String,
    val title: String,
    val showTitle: String?,
    val durationMinutes: Int,
    val artwork: ArtworkUiModel,
    val playback: PlaybackVisual,
    val resume: ResumeUiModel?,
)

internal data class ResumeUiModel(val listenedFraction: Float, val remainingMinutes: Int)
