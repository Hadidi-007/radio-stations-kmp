package hadidi.radio.stations.feature.replays

import hadidi.radio.stations.core.domain.model.Episode
import hadidi.radio.stations.core.domain.model.EpisodeId
import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.model.ResumePoint
import hadidi.radio.stations.core.ui.mapper.ArtworkMapper
import hadidi.radio.stations.core.ui.mapper.PlaybackVisualMapper
import hadidi.radio.stations.feature.replays.model.EpisodeListUiState
import hadidi.radio.stations.feature.replays.model.EpisodeUiModel
import hadidi.radio.stations.feature.replays.model.ReplayChannelUiModel
import hadidi.radio.stations.feature.replays.model.ReplaysUiState
import hadidi.radio.stations.feature.replays.model.ResumeUiModel
import kotlinx.collections.immutable.toImmutableList

internal class ReplaysUiStateMapper(
    private val artworkMapper: ArtworkMapper,
    private val playbackVisualMapper: PlaybackVisualMapper,
) {

    fun map(
        selectedChannel: ReplayChannel,
        catalog: EpisodesCatalog,
        playback: Playback,
        resumePoints: Map<EpisodeId, ResumePoint>,
    ): ReplaysUiState = ReplaysUiState(
        channels = ReplayChannel.entries
            .map { channel ->
                ReplayChannelUiModel(
                    brandId = channel.brandId.value,
                    title = channel.title,
                    isSelected = channel == selectedChannel,
                )
            }
            .toImmutableList(),
        episodes = when (catalog) {
            EpisodesCatalog.Loading -> EpisodeListUiState.Loading

            EpisodesCatalog.Failed -> EpisodeListUiState.Error

            is EpisodesCatalog.Loaded -> if (catalog.episodes.isEmpty()) {
                EpisodeListUiState.Empty
            } else {
                EpisodeListUiState.Content(
                    episodes = catalog.episodes
                        .map { episode -> episode.toUiModel(playback, resumePoints[episode.id]) }
                        .toImmutableList(),
                    isRefreshing = catalog.isRefreshing,
                )
            }
        },
    )

    private fun Episode.toUiModel(playback: Playback, resumePoint: ResumePoint?): EpisodeUiModel = EpisodeUiModel(
        id = id.value,
        title = title,
        showTitle = showTitle,
        durationMinutes = duration.inWholeMinutes.toInt().coerceAtLeast(1),
        artwork = artworkMapper.map(this),
        playback = playbackVisualMapper.map(playback, this),
        resume = resumePoint?.toUiModel(),
    )

    private fun ResumePoint.toUiModel(): ResumeUiModel = ResumeUiModel(
        listenedFraction = listenedFraction,
        remainingMinutes = remaining.inWholeMinutes.toInt().coerceAtLeast(1),
    )
}
