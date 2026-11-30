package hadidi.radio.stations.core.data.mapper

import hadidi.radio.stations.core.domain.model.PlaybackStatus
import hadidi.radio.stations.core.player.AudioPlayerStatus

internal class PlaybackStatusMapper {

    /** A media stays loaded until it is explicitly stopped: an idle native player reads as paused. */
    fun map(status: AudioPlayerStatus): PlaybackStatus = when (status) {
        AudioPlayerStatus.BUFFERING -> PlaybackStatus.BUFFERING

        AudioPlayerStatus.PLAYING -> PlaybackStatus.PLAYING

        AudioPlayerStatus.IDLE,
        AudioPlayerStatus.PAUSED,
        -> PlaybackStatus.PAUSED

        AudioPlayerStatus.FAILED -> PlaybackStatus.ERROR
    }
}
