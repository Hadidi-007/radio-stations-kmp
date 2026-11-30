package hadidi.radio.stations.core.data.mapper

import hadidi.radio.stations.core.domain.model.PlaybackProgress
import hadidi.radio.stations.core.domain.model.buildPlaybackProgress
import hadidi.radio.stations.core.player.AudioProgress
import kotlin.time.Duration.Companion.milliseconds

internal class PlaybackProgressMapper {

    fun map(progress: AudioProgress): PlaybackProgress? = buildPlaybackProgress(
        position = progress.positionMillis.milliseconds,
        duration = progress.durationMillis.milliseconds,
    )
}
