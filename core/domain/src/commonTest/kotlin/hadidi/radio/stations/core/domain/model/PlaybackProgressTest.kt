package hadidi.radio.stations.core.domain.model

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class PlaybackProgressTest :
    FunSpec({

        ProgressScenario.entries.forEach { scenario ->
            test("Given ${scenario.name}, When building a progress, Then it is ${scenario.expected}") {
                buildPlaybackProgress(
                    position = scenario.position,
                    duration = scenario.duration,
                ) shouldBe scenario.expected
            }
        }

        test("Given a progress, When reading its fraction, Then it is the share already played") {
            buildPlaybackProgress(position = 7.minutes, duration = 28.minutes)?.fraction shouldBe 0.25f
        }
    })

private enum class ProgressScenario(val position: Duration, val duration: Duration, val expected: PlaybackProgress?) {
    A_POSITION_WITHIN_THE_MEDIA(90.seconds, 30.minutes, PlaybackProgress(90.seconds, 30.minutes)),
    AN_UNKNOWN_DURATION(10.seconds, Duration.ZERO, null),
    A_NEGATIVE_POSITION((-2).seconds, 30.minutes, PlaybackProgress(Duration.ZERO, 30.minutes)),
    A_POSITION_PAST_THE_END(31.minutes, 30.minutes, PlaybackProgress(30.minutes, 30.minutes)),
}
