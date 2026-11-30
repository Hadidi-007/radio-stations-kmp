package hadidi.radio.stations.core.data.mapper

import hadidi.radio.stations.core.database.ResumePointEntity
import hadidi.radio.stations.core.testing.aResumePoint
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class ResumePointEntityMapperTest :
    FunSpec({

        val resumePointEntityMapper = ResumePointEntityMapper()

        test("Given a resume point, When mapping it, Then the row stores milliseconds and the update time") {
            val updatedAt = Instant.fromEpochMilliseconds(1_795_878_462_000)

            resumePointEntityMapper.map(aResumePoint(position = 12.minutes), updatedAt = updatedAt) shouldBe
                ResumePointEntity(
                    episodeId = "EPISODE_1",
                    positionMillis = 720_000,
                    durationMillis = 1_800_000,
                    updatedAtMillis = 1_795_878_462_000,
                )
        }
    })
