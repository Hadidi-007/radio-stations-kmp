package hadidi.radio.stations.feature.player

import hadidi.radio.stations.core.domain.model.Episode
import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.model.PlaybackProgress
import hadidi.radio.stations.core.domain.model.Station
import hadidi.radio.stations.core.ui.mapper.ArtworkMapper
import hadidi.radio.stations.core.ui.mapper.PlaybackVisualMapper
import hadidi.radio.stations.feature.player.model.NowPlayingUiModel
import hadidi.radio.stations.feature.player.model.PlayerUiState
import hadidi.radio.stations.feature.player.model.ProgressUiModel
import kotlin.math.ceil
import kotlin.time.Duration
import kotlin.time.DurationUnit

internal class PlayerUiStateMapper(
    private val artworkMapper: ArtworkMapper,
    private val playbackVisualMapper: PlaybackVisualMapper,
) {

    fun map(playback: Playback): PlayerUiState = PlayerUiState(
        nowPlaying = when (playback) {
            Playback.Idle -> null

            is Playback.Active -> NowPlayingUiModel(
                title = playback.playable.title,
                subtitle = when (val playable = playback.playable) {
                    is Station -> playable.description
                    is Episode -> playable.showTitle
                },
                artwork = artworkMapper.map(playback.playable),
                playback = playbackVisualMapper.map(playback.status),
                progress = playback.progress?.toUiModel(),
            )
        },
    )

    private fun PlaybackProgress.toUiModel(): ProgressUiModel = ProgressUiModel(
        fraction = fraction,
        elapsedLabel = position.toClockLabel(),
        remainingLabel = (duration - position).coerceAtLeast(Duration.ZERO).toClockLabel(),
        remainingMinutes = ceil(
            (duration - position).coerceAtLeast(Duration.ZERO).toDouble(DurationUnit.MINUTES),
        ).toInt(),
    )
}

/** "4:05" under an hour, "1:02:09" above. A plain formatting conversion: an extension is enough. */
internal fun Duration.toClockLabel(): String = toComponents { hours, minutes, seconds, _ ->
    val paddedSeconds = seconds.toString().padStart(2, '0')
    if (hours > 0) "$hours:${minutes.toString().padStart(2, '0')}:$paddedSeconds" else "$minutes:$paddedSeconds"
}
