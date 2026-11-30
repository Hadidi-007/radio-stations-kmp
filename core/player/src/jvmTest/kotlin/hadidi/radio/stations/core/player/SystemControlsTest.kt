package hadidi.radio.stations.core.player

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class SystemControlsTest :
    FunSpec({

        RemotePlayScenario.entries.forEach { scenario ->
            test(
                "Given ${scenario.name}, When play comes from a system control, Then reconnect is ${scenario.reconnects}",
            ) {
                SystemControls.reconnectsToLiveEdge(isLive = scenario.isLive, isPaused = scenario.isPaused) shouldBe
                    scenario.reconnects
            }
        }
    })

private enum class RemotePlayScenario(val isLive: Boolean, val isPaused: Boolean, val reconnects: Boolean) {
    A_PAUSED_LIVE(isLive = true, isPaused = true, reconnects = true),
    A_PLAYING_LIVE(isLive = true, isPaused = false, reconnects = false),
    A_PAUSED_REPLAY(isLive = false, isPaused = true, reconnects = false),
    A_PLAYING_REPLAY(isLive = false, isPaused = false, reconnects = false),
}
