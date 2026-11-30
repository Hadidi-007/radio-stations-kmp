package hadidi.radio.stations.core.domain.usecase

import hadidi.radio.stations.core.domain.model.EpisodeId
import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.model.PlaybackStatus
import hadidi.radio.stations.core.testing.FakePlayerRepository
import hadidi.radio.stations.core.testing.FakeResumePointsRepository
import hadidi.radio.stations.core.testing.FakeResumePointsRepository.Write
import hadidi.radio.stations.core.testing.aResumePoint
import hadidi.radio.stations.core.testing.anActivePlayback
import hadidi.radio.stations.core.testing.anEpisode
import hadidi.radio.stations.core.testing.anEpisodePlayback
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class RecordResumePointsUseCaseTest :
    FunSpec({

        isolationMode = IsolationMode.InstancePerRoot

        val playerRepository = FakePlayerRepository()
        val resumePointsRepository = FakeResumePointsRepository()

        val recordResumePointsUseCase = RecordResumePointsUseCase(
            playerRepository = playerRepository,
            resumePointsRepository = resumePointsRepository,
        )

        fun givenPlaybacks(vararg playbacks: Playback) {
            playerRepository.setPlaybackSequence(*playbacks)
        }

        fun playing(position: Duration, episodeId: String = "EPISODE_1") = anEpisodePlayback(
            episode = anEpisode(id = episodeId),
            status = PlaybackStatus.PLAYING,
            position = position,
            duration = 30.minutes,
        )

        fun paused(position: Duration) =
            anEpisodePlayback(status = PlaybackStatus.PAUSED, position = position, duration = 30.minutes)

        fun saved(position: Duration) = Write.Save(aResumePoint(position = position))

        test("Given a replay that plays, When less than 5 s of progress happened, Then nothing is written") {
            givenPlaybacks(playing(10.minutes), playing(10.minutes + 2.seconds), playing(10.minutes + 4.seconds))

            recordResumePointsUseCase()

            resumePointsRepository.writes.shouldBeEmpty()
        }

        test("Given a replay that plays, When 5 s of progress happened, Then its position is saved") {
            givenPlaybacks(playing(10.minutes), playing(10.minutes + 2.seconds), playing(10.minutes + 5.seconds))

            recordResumePointsUseCase()

            resumePointsRepository.writes shouldBe listOf(saved(10.minutes + 5.seconds))
        }

        test("Given a replay that plays, When it is paused, Then the exact position is saved at once") {
            givenPlaybacks(playing(10.minutes), paused(10.minutes + 1.seconds))

            recordResumePointsUseCase()

            resumePointsRepository.writes shouldBe listOf(saved(10.minutes + 1.seconds))
        }

        test("Given a paused replay, When the listener seeks in it, Then the new position is saved") {
            givenPlaybacks(paused(10.minutes), paused(20.minutes))

            recordResumePointsUseCase()

            resumePointsRepository.writes shouldBe listOf(saved(20.minutes))
        }

        test("Given a replay that reaches its end, When it stops, Then its resume point is deleted") {
            givenPlaybacks(playing(30.minutes - 1.seconds), paused(30.minutes))

            recordResumePointsUseCase()

            resumePointsRepository.writes shouldBe listOf(Write.Delete(EpisodeId("EPISODE_1")))
        }

        test("Given a new replay, When its first state still shows another position, Then nothing is written") {
            // While a new item loads, the player may expose the position of the previous one, or 0.
            givenPlaybacks(playing(10.minutes, episodeId = "EPISODE_1"), playing(0.seconds, episodeId = "EPISODE_2"))

            recordResumePointsUseCase()

            resumePointsRepository.writes.shouldBeEmpty()
        }

        test("Given a replay that loads, When it buffers or fails, Then these states never overwrite the position") {
            givenPlaybacks(
                playing(10.minutes),
                anEpisodePlayback(status = PlaybackStatus.BUFFERING, position = 0.seconds, duration = 30.minutes),
                anEpisodePlayback(status = PlaybackStatus.ERROR, position = 0.seconds, duration = 30.minutes),
            )

            recordResumePointsUseCase()

            resumePointsRepository.writes.shouldBeEmpty()
        }

        test("Given a live station, When it plays then pauses, Then nothing is written") {
            givenPlaybacks(
                anActivePlayback(status = PlaybackStatus.PLAYING),
                anActivePlayback(status = PlaybackStatus.PAUSED),
            )

            recordResumePointsUseCase()

            resumePointsRepository.writes.shouldBeEmpty()
        }

        test("Given the database fails, When a position is saved, Then recording goes on with the next ones") {
            resumePointsRepository.failNextSave(IllegalStateException("disk full"))
            givenPlaybacks(playing(10.minutes), playing(10.minutes + 5.seconds), paused(10.minutes + 6.seconds))

            recordResumePointsUseCase()

            resumePointsRepository.writes shouldBe listOf(saved(10.minutes + 5.seconds), saved(10.minutes + 6.seconds))
        }

        test("Given a replay that plays, When the player is closed, Then its last position is saved") {
            givenPlaybacks(playing(10.minutes), playing(10.minutes + 4.seconds), Playback.Idle)

            recordResumePointsUseCase()

            resumePointsRepository.writes shouldBe listOf(saved(10.minutes + 4.seconds))
        }

        test("Given a replay that plays, When a station is started, Then the replay's last position is saved") {
            givenPlaybacks(playing(10.minutes), playing(10.minutes + 4.seconds), anActivePlayback())

            recordResumePointsUseCase()

            resumePointsRepository.writes shouldBe listOf(saved(10.minutes + 4.seconds))
        }

        test(
            "Given a replay that plays, When another replay is started, Then only the first one's last position is saved",
        ) {
            givenPlaybacks(
                playing(10.minutes),
                playing(10.minutes + 4.seconds),
                playing(10.minutes + 4.seconds, episodeId = "EPISODE_2"),
            )

            recordResumePointsUseCase()

            resumePointsRepository.writes shouldBe listOf(saved(10.minutes + 4.seconds))
        }

        test("Given a paused replay, When a 5 s skip lands a few ms short, Then the new position is still saved") {
            givenPlaybacks(paused(10.minutes), paused(10.minutes + 4.seconds + 990.milliseconds))

            recordResumePointsUseCase()

            resumePointsRepository.writes shouldBe listOf(saved(10.minutes + 4.seconds + 990.milliseconds))
        }
    })
