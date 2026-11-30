package hadidi.radio.stations.core.ui.mapper

import hadidi.radio.stations.core.designsystem.components.PlaybackVisual
import hadidi.radio.stations.core.domain.model.Playable
import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.model.PlaybackStatus
import hadidi.radio.stations.core.domain.model.isSameItemAs

class PlaybackVisualMapper {

    /** How [playable] looks in a list, given what the player currently holds. */
    fun map(playback: Playback, playable: Playable): PlaybackVisual {
        val active = playback as? Playback.Active
        return if (active != null && active.playable.isSameItemAs(playable)) map(active.status) else PlaybackVisual.NONE
    }

    fun map(status: PlaybackStatus): PlaybackVisual = when (status) {
        PlaybackStatus.BUFFERING -> PlaybackVisual.BUFFERING
        PlaybackStatus.PLAYING -> PlaybackVisual.PLAYING
        PlaybackStatus.PAUSED -> PlaybackVisual.PAUSED
        PlaybackStatus.ERROR -> PlaybackVisual.ERROR
    }
}
