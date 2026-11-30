package hadidi.radio.stations.core.domain.model

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Where the listener left a replay, to start it again from there.
 * Instances can only be created through [buildResumePoint], which decides what is worth resuming.
 */
@ConsistentCopyVisibility
data class ResumePoint internal constructor(val episodeId: EpisodeId, val position: Duration, val duration: Duration) {

    val remaining: Duration get() = duration - position

    val listenedFraction: Float get() = (position / duration).toFloat()
}

/**
 * `null` when there is nothing to resume: the episode was barely started, or it is (almost) finished,
 * in which case it starts again from the beginning.
 */
fun buildResumePoint(episodeId: EpisodeId, position: Duration, duration: Duration): ResumePoint? {
    val heard = position.coerceIn(Duration.ZERO, duration.coerceAtLeast(Duration.ZERO))
    val isWorthResuming = duration.isPositive() && heard >= MINIMUM_HEARD && duration - heard > FINISHED_MARGIN
    return if (isWorthResuming) ResumePoint(episodeId = episodeId, position = heard, duration = duration) else null
}

/** Below this, the listener only sampled the episode. */
internal val MINIMUM_HEARD = 15.seconds

/** The last seconds are usually credits: an episode stopped there counts as finished. */
internal val FINISHED_MARGIN = 20.seconds
