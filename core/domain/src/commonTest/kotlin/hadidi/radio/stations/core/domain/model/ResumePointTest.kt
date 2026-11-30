package hadidi.radio.stations.core.domain.model

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class ResumePointTest :
    FunSpec({

        val episodeId = EpisodeId("EPISODE_1")

        ResumeScenario.entries.forEach { scenario ->
            test("Given ${scenario.name}, When building a resume point, Then it is kept: ${scenario.isKept}") {
                val resumePoint = buildResumePoint(episodeId, scenario.position, scenario.duration)

                (resumePoint != null) shouldBe scenario.isKept
            }
        }

        test(
            "Given a replay heard for a third, When building its resume point, Then remaining time and fraction follow",
        ) {
            val resumePoint = buildResumePoint(
                episodeId,
                position = 10.minutes,
                duration = 30.minutes,
            ).shouldNotBeNull()

            resumePoint.remaining shouldBe 20.minutes
            resumePoint.listenedFraction shouldBe (1f / 3f plusOrMinus 0.001f)
        }

        test("Given a position beyond the duration, When building a resume point, Then it counts as finished") {
            buildResumePoint(episodeId, position = 31.minutes, duration = 30.minutes).shouldBeNull()
        }
    })

private enum class ResumeScenario(val position: Duration, val duration: Duration, val isKept: Boolean) {
    BARELY_STARTED(10.seconds, 30.minutes, isKept = false),
    JUST_ENOUGH_HEARD(15.seconds, 30.minutes, isKept = true),
    IN_THE_MIDDLE(12.minutes, 30.minutes, isKept = true),
    IN_THE_CREDITS(30.minutes - 20.seconds, 30.minutes, isKept = false),
    JUST_BEFORE_THE_CREDITS(30.minutes - 21.seconds, 30.minutes, isKept = true),
    UNKNOWN_DURATION(5.minutes, Duration.ZERO, isKept = false),
}
