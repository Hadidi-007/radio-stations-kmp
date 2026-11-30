package hadidi.radio.stations.shared

import hadidi.radio.stations.core.domain.usecase.RecordResumePointsUseCase
import io.kotest.core.spec.style.FunSpec
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler

class ResumePointsRecorderTest :
    FunSpec({

        test("Given a recorder already started, When starting it again, Then a single collector follows the player") {
            val recordResumePointsUseCase = mockk<RecordResumePointsUseCase> {
                coEvery { this@mockk.invoke() } coAnswers { awaitCancellation() }
            }
            val scheduler = TestCoroutineScheduler()
            val recorder = ResumePointsRecorder(
                recordResumePointsUseCase = recordResumePointsUseCase,
                dispatcher = StandardTestDispatcher(scheduler),
            )

            recorder.start()
            recorder.start()
            scheduler.runCurrent()

            coVerify(exactly = 1) { recordResumePointsUseCase() }
        }
    })
