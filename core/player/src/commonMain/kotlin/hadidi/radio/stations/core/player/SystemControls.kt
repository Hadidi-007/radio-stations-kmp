package hadidi.radio.stations.core.player

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * System controls (notification, lock screen, headphones, Control Center) act on the native player directly,
 * without a round trip through the app. They follow the same rules as the in-app buttons, written here once
 * for both platforms.
 */
object SystemControls {

    /** Step of the system skip buttons; a test keeps it equal to the app's `SEEK_STEP`. */
    val SEEK_STEP: Duration = 5.seconds

    /** A paused live stream is reconnected rather than resumed on a stale buffer, like `PlayOrPauseUseCase` does. */
    fun reconnectsToLiveEdge(isLive: Boolean, isPaused: Boolean): Boolean = isLive && isPaused
}
