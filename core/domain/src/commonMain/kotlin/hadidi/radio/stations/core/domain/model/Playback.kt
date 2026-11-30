package hadidi.radio.stations.core.domain.model

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

sealed interface Playback {

    data object Idle : Playback

    /** [progress] only exists for replays: a live stream has neither a position nor a duration. */
    data class Active(val playable: Playable, val status: PlaybackStatus, val progress: PlaybackProgress?) : Playback
}

enum class PlaybackStatus {
    BUFFERING,
    PLAYING,
    PAUSED,
    ERROR,
}

/** Instances can only be created through [buildPlaybackProgress]: the duration is known and the position within it. */
@ConsistentCopyVisibility
data class PlaybackProgress internal constructor(val position: Duration, val duration: Duration) {
    val fraction: Float get() = (position / duration).toFloat()
}

/** `null` while the duration is unknown. A position reported outside the media is brought back within it. */
fun buildPlaybackProgress(position: Duration, duration: Duration): PlaybackProgress? {
    if (!duration.isPositive()) return null
    return PlaybackProgress(position = position.coerceIn(Duration.ZERO, duration), duration = duration)
}

/** Step of the skip buttons of the player. */
val SEEK_STEP: Duration = 5.seconds

fun Playback.isOnAir(): Boolean =
    this is Playback.Active && (status == PlaybackStatus.PLAYING || status == PlaybackStatus.BUFFERING)
