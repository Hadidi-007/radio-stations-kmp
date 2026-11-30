package hadidi.radio.stations.core.testing

import hadidi.radio.stations.core.domain.model.EpisodeId
import hadidi.radio.stations.core.domain.model.ResumePoint
import hadidi.radio.stations.core.domain.model.buildResumePoint
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

fun aResumePoint(
    episodeId: String = "EPISODE_1",
    position: Duration = 12.minutes,
    duration: Duration = 30.minutes,
): ResumePoint = requireNotNull(buildResumePoint(EpisodeId(episodeId), position, duration))
