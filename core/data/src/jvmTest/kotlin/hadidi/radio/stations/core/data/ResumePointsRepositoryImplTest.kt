package hadidi.radio.stations.core.data

import app.cash.turbine.test
import hadidi.radio.stations.core.data.mapper.ResumePointEntityMapper
import hadidi.radio.stations.core.data.mapper.ResumePointMapper
import hadidi.radio.stations.core.database.ResumePointDao
import hadidi.radio.stations.core.database.ResumePointEntity
import hadidi.radio.stations.core.domain.model.EpisodeId
import hadidi.radio.stations.core.testing.aResumePoint
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.mockk.clearMocks
import io.mockk.coEvery
import io.mockk.coVerifyOrder
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class ResumePointsRepositoryImplTest :
    FunSpec({

        val dao = mockk<ResumePointDao>(relaxUnitFun = true)
        val now = Instant.fromEpochMilliseconds(1_795_878_462_000)
        val clock = object : Clock {
            override fun now(): Instant = now
        }

        val repository = ResumePointsRepositoryImpl(
            resumePointDao = dao,
            clock = clock,
            resumePointMapper = ResumePointMapper(),
            resumePointEntityMapper = ResumePointEntityMapper(),
        )

        fun entity(episodeId: String = "EPISODE_1", positionMillis: Long = 720_000, durationMillis: Long = 1_800_000) =
            ResumePointEntity(
                episodeId = episodeId,
                positionMillis = positionMillis,
                durationMillis = durationMillis,
                updatedAtMillis = 0,
            )

        beforeTest { clearMocks(dao) }

        test("Given saved rows, When observing, Then they are keyed by episode and invalid ones are dropped") {
            every { dao.observeAll() } returns flowOf(
                listOf(entity(), entity(episodeId = "FINISHED", positionMillis = 1_800_000)),
            )

            repository.observeResumePoints().test {
                awaitItem() shouldBe mapOf(EpisodeId("EPISODE_1") to aResumePoint(position = 12.minutes))
                awaitComplete()
            }
        }

        test("Given a saved row, When reading an episode, Then its resume point is returned") {
            coEvery { dao.find("EPISODE_1") } returns entity()

            repository.getResumePoint(EpisodeId("EPISODE_1")) shouldBe aResumePoint(position = 12.minutes)
        }

        test("Given no saved row, When reading an episode, Then there is no resume point") {
            coEvery { dao.find(any()) } returns null

            repository.getResumePoint(EpisodeId("EPISODE_1")).shouldBeNull()
        }

        test(
            "Given a resume point, When saving it, Then it is stamped with the current time and the table is trimmed",
        ) {
            repository.save(aResumePoint(position = 12.minutes))

            coVerifyOrder {
                dao.upsert(entity().copy(updatedAtMillis = now.toEpochMilliseconds()))
                dao.keepMostRecent(MAX_RESUME_POINTS)
            }
        }
    })
