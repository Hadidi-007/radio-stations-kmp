package hadidi.radio.stations.core.data

import hadidi.radio.stations.core.domain.model.SEEK_STEP
import hadidi.radio.stations.core.player.SystemControls
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/** The app and the system controls skip by the same step: each side of the architecture writes it once. */
class SeekStepTest :
    FunSpec({

        test("Given the in-app and system skip buttons, When comparing their steps, Then they are equal") {
            SystemControls.SEEK_STEP shouldBe SEEK_STEP
        }
    })
