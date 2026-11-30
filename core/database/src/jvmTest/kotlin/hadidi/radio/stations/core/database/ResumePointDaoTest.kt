package hadidi.radio.stations.core.database

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import app.cash.turbine.test
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

class ResumePointDaoTest :
    FunSpec({

        lateinit var database: RadioStationsDatabase
        lateinit var dao: ResumePointDao

        beforeTest {
            database = Room.inMemoryDatabaseBuilder<RadioStationsDatabase>()
                .setDriver(BundledSQLiteDriver())
                .setQueryCoroutineContext(Dispatchers.IO)
                .build()
            dao = database.resumePointDao()
        }

        afterTest { database.close() }

        test("Given a saved resume point, When it is read back, Then every column is restored") {
            val saved = aResumePointEntity()

            dao.upsert(saved)

            dao.find(saved.episodeId) shouldBe saved
        }

        test("Given a saved resume point, When the same episode is saved again, Then the row is replaced") {
            dao.upsert(aResumePointEntity(positionMillis = 60_000))

            dao.upsert(aResumePointEntity(positionMillis = 120_000, updatedAtMillis = 2))

            dao.observeAll().test {
                awaitItem() shouldContainExactly listOf(
                    aResumePointEntity(positionMillis = 120_000, updatedAtMillis = 2),
                )
            }
        }

        test("Given a saved resume point, When it is deleted, Then the episode has no resume point anymore") {
            dao.upsert(aResumePointEntity())

            dao.delete(EPISODE_ID)

            dao.find(EPISODE_ID).shouldBeNull()
        }

        test("Given an observer, When resume points are written, Then it receives every new state of the table") {
            dao.observeAll().test {
                awaitItem().shouldBeEmpty()

                dao.upsert(aResumePointEntity())
                awaitItem() shouldContainExactly listOf(aResumePointEntity())

                dao.delete(EPISODE_ID)
                awaitItem().shouldBeEmpty()
            }
        }

        test("Given more rows than the limit, When the table is trimmed, Then only the most recently updated remain") {
            (1..4).forEach { index ->
                dao.upsert(aResumePointEntity(episodeId = "EPISODE_$index", updatedAtMillis = index.toLong()))
            }

            dao.keepMostRecent(count = 2)

            dao.observeAll().test {
                awaitItem().map(
                    ResumePointEntity::episodeId,
                ) shouldContainExactlyInAnyOrder listOf("EPISODE_3", "EPISODE_4")
            }
        }
    })

private const val EPISODE_ID = "EPISODE_1"

private fun aResumePointEntity(
    episodeId: String = EPISODE_ID,
    positionMillis: Long = 90_000,
    durationMillis: Long = 1_800_000,
    updatedAtMillis: Long = 1,
) = ResumePointEntity(
    episodeId = episodeId,
    positionMillis = positionMillis,
    durationMillis = durationMillis,
    updatedAtMillis = updatedAtMillis,
)
