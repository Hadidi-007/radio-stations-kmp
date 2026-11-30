package hadidi.radio.stations.core.domain.usecase

import app.cash.turbine.test
import hadidi.radio.stations.core.testing.FakeResumePointsRepository
import hadidi.radio.stations.core.testing.aResumePoint
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ObserveResumePointsUseCaseTest :
    FunSpec({

        test("Given saved resume points, When observing, Then they are emitted by episode") {
            val resumePoint = aResumePoint()
            val resumePointsRepository = FakeResumePointsRepository(resumePoint)

            ObserveResumePointsUseCase(resumePointsRepository = resumePointsRepository)().test {
                awaitItem() shouldBe mapOf(resumePoint.episodeId to resumePoint)
            }
        }

        test("Given the local database fails, When observing, Then no resume point is emitted instead of an error") {
            val resumePointsRepository = FakeResumePointsRepository()
            resumePointsRepository.failure = IllegalStateException("database")

            ObserveResumePointsUseCase(resumePointsRepository = resumePointsRepository)().test {
                awaitItem() shouldBe emptyMap()
                awaitComplete()
            }
        }
    })
