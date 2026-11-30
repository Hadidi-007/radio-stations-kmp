package hadidi.radio.stations.core.domain.repository

import hadidi.radio.stations.core.domain.model.Playable
import hadidi.radio.stations.core.domain.model.Playback
import kotlinx.coroutines.flow.Flow
import kotlin.time.Duration

interface PlayerRepository {

    /** Never fails: a broken state reads as [Playback.Idle] until the player reports a usable one again. */
    fun observePlayback(): Flow<Playback>

    /**
     * Loads [playable] and starts it at [startAt] (ignored for a station, which always starts at the live edge).
     * Starting at a position avoids racing a seek against the loading of the new media.
     */
    fun play(playable: Playable, startAt: Duration = Duration.ZERO)

    fun pause()

    fun resume()

    fun seekTo(position: Duration)

    fun stop()
}
