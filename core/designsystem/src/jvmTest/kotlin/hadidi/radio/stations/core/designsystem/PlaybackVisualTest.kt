package hadidi.radio.stations.core.designsystem

import hadidi.radio.stations.core.designsystem.components.PlaybackVisual
import hadidi.radio.stations.core.designsystem.components.isCurrent
import hadidi.radio.stations.core.designsystem.components.isOnAir
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/** The rows and the player all pick "Pause" or "Play" from this flag: it must agree with what is heard. */
class PlaybackVisualTest :
    FunSpec({

        OnAirScenario.entries.forEach { scenario ->
            test("Given a ${scenario.playback} item, When reading isOnAir, Then it is ${scenario.expected}") {
                scenario.playback.isOnAir shouldBe scenario.expected
            }
        }

        PlaybackVisual.entries.forEach { visual ->
            test("Given $visual, When asking if it is the current item, Then it is ${visual != PlaybackVisual.NONE}") {
                visual.isCurrent shouldBe (visual != PlaybackVisual.NONE)
            }
        }
    })

private enum class OnAirScenario(val playback: PlaybackVisual, val expected: Boolean) {
    NONE(playback = PlaybackVisual.NONE, expected = false),
    BUFFERING(playback = PlaybackVisual.BUFFERING, expected = true),
    PLAYING(playback = PlaybackVisual.PLAYING, expected = true),
    PAUSED(playback = PlaybackVisual.PAUSED, expected = false),
    ERROR(playback = PlaybackVisual.ERROR, expected = false),
}
