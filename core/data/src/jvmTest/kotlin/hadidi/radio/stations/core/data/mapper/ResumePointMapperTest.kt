package hadidi.radio.stations.core.data.mapper

import hadidi.radio.stations.core.database.ResumePointEntity
import hadidi.radio.stations.core.testing.aResumePoint
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.minutes

class ResumePointMapperTest :
    FunSpec({

        val resumePointMapper = ResumePointMapper()

        fun entity(positionMillis: Long) = ResumePointEntity(
            episodeId = "EPISODE_1",
            positionMillis = positionMillis,
            durationMillis = 1_800_000,
            updatedAtMillis = 0,
        )

        test("Given a saved row, When mapping it, Then it becomes the resume point of its episode") {
            resumePointMapper.map(entity(positionMillis = 720_000)) shouldBe aResumePoint(position = 12.minutes)
        }

        test("Given a row at the end of its episode, When mapping it, Then the domain rules drop it") {
            resumePointMapper.map(entity(positionMillis = 1_800_000)).shouldBeNull()
        }
    })
