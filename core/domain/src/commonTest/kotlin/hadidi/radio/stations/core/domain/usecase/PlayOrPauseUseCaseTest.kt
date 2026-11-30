package hadidi.radio.stations.core.domain.usecase

import hadidi.radio.stations.core.domain.model.Playable
import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.model.PlaybackStatus
import hadidi.radio.stations.core.testing.FakePlayerRepository
import hadidi.radio.stations.core.testing.FakePlayerRepository.Command
import hadidi.radio.stations.core.testing.FakeResumePointsRepository
import hadidi.radio.stations.core.testing.aResumePoint
import hadidi.radio.stations.core.testing.anActivePlayback
import hadidi.radio.stations.core.testing.anEpisode
import hadidi.radio.stations.core.testing.anEpisodePlayback
import hadidi.radio.stations.core.testing.fipRock
import hadidi.radio.stations.core.testing.franceInter
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.result.shouldBeFailure
import io.kotest.matchers.result.shouldBeSuccess
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

class PlayOrPauseUseCaseTest :
    FunSpec({

        isolationMode = IsolationMode.InstancePerRoot

        val playerRepository = FakePlayerRepository()
        val resumePointsRepository = FakeResumePointsRepository()

        val playOrPauseUseCase = PlayOrPauseUseCase(
            playerRepository = playerRepository,
            resumePointsRepository = resumePointsRepository,
            playerCommands = PlayerCommands(),
        )

        PlayOrPauseScenario.entries.forEach { scenario ->
            test("Given ${scenario.name}, When the item is selected, Then the player receives ${scenario.expected}") {
                playerRepository.playback.value = scenario.playback

                playOrPauseUseCase(scenario.selected).shouldBeSuccess()

                playerRepository.verifyOnly(scenario.expected, scenario.selected, scenario.expectedStart)
            }
        }

        test("Given a replay left at 12 min last time, When it is selected, Then it starts again at 12 min") {
            resumePointsRepository.save(aResumePoint(episodeId = "EPISODE_1", position = 12.minutes))

            playOrPauseUseCase(anEpisode()).shouldBeSuccess()

            playerRepository.verifyOnly(PlayerCommand.PLAY, anEpisode(), startAt = 12.minutes)
        }

        test(
            "Given the resume points cannot be read, When a replay is selected, Then it still plays from the beginning",
        ) {
            resumePointsRepository.failure = IllegalStateException("database")

            playOrPauseUseCase(anEpisode()).shouldBeSuccess()

            playerRepository.verifyOnly(PlayerCommand.PLAY, anEpisode(), startAt = Duration.ZERO)
        }

        test("Given a paused replay, When it is selected again, Then the player position wins over the saved one") {
            playerRepository.playback.value = anEpisodePlayback(status = PlaybackStatus.PAUSED)

            playOrPauseUseCase(anEpisode()).shouldBeSuccess()

            playerRepository.verifyOnly(PlayerCommand.RESUME)
            resumePointsRepository.reads.shouldBeEmpty()
        }

        test("Given a station, When it is selected, Then no resume point is looked up") {
            playOrPauseUseCase(franceInter()).shouldBeSuccess()

            resumePointsRepository.reads.shouldBeEmpty()
        }

        test(
            "Given a replay that failed while loading, When it is selected again, Then it reloads at its resume point",
        ) {
            playerRepository.playback.value = Playback.Active(
                playable = anEpisode(),
                status = PlaybackStatus.ERROR,
                progress = null,
            )
            resumePointsRepository.save(aResumePoint(episodeId = "EPISODE_1", position = 20.minutes))

            playOrPauseUseCase(anEpisode()).shouldBeSuccess()

            playerRepository.verifyOnly(PlayerCommand.PLAY, anEpisode(), startAt = 20.minutes)
        }

        test("Given the player fails, When an item is selected, Then a failure is returned instead of throwing") {
            playerRepository.failure = IllegalStateException("player")

            playOrPauseUseCase(franceInter()).shouldBeFailure()
        }

        test("Given a tap on episode A then on B, When A still waits on the database, Then B is played last") {
            val episodeA = anEpisode(id = "EPISODE_A")
            val episodeB = anEpisode(id = "EPISODE_B")
            val databaseAnswersForA = resumePointsRepository.holdReadsOf(episodeA.id)

            coroutineScope {
                launch(start = CoroutineStart.UNDISPATCHED) { playOrPauseUseCase(episodeA) }
                launch(start = CoroutineStart.UNDISPATCHED) { playOrPauseUseCase(episodeB) }
                databaseAnswersForA.complete(Unit)
            }

            playerRepository.commands.filterIsInstance<Command.Play>().map(Command.Play::playable) shouldBe
                listOf(episodeA, episodeB)
        }
    })

private enum class PlayOrPauseScenario(
    val selected: Playable,
    val playback: Playback,
    val expected: PlayerCommand,
    val expectedStart: Duration = Duration.ZERO,
) {
    NOTHING_LOADED(franceInter(), Playback.Idle, PlayerCommand.PLAY),
    SAME_STATION_PLAYING(franceInter(), anActivePlayback(status = PlaybackStatus.PLAYING), PlayerCommand.PAUSE),
    SAME_STATION_BUFFERING(franceInter(), anActivePlayback(status = PlaybackStatus.BUFFERING), PlayerCommand.PAUSE),
    SAME_STATION_PAUSED_RESTARTS_AT_LIVE_EDGE(
        franceInter(),
        anActivePlayback(status = PlaybackStatus.PAUSED),
        PlayerCommand.PLAY,
    ),
    SAME_STATION_IN_ERROR(franceInter(), anActivePlayback(status = PlaybackStatus.ERROR), PlayerCommand.PLAY),
    OTHER_STATION_PLAYING(franceInter(), anActivePlayback(station = fipRock()), PlayerCommand.PLAY),
    SAME_EPISODE_PLAYING(anEpisode(), anEpisodePlayback(status = PlaybackStatus.PLAYING), PlayerCommand.PAUSE),
    SAME_EPISODE_PAUSED_RESUMES(anEpisode(), anEpisodePlayback(status = PlaybackStatus.PAUSED), PlayerCommand.RESUME),
    SAME_EPISODE_IN_ERROR_RELOADS_WHERE_IT_STOPPED(
        anEpisode(),
        anEpisodePlayback(status = PlaybackStatus.ERROR, position = 40.minutes, duration = 50.minutes),
        PlayerCommand.PLAY,
        expectedStart = 40.minutes,
    ),
    SAME_EPISODE_WITH_REFRESHED_METADATA_PLAYING(
        anEpisode(title = "Titre corrigé par la rédaction"),
        anEpisodePlayback(status = PlaybackStatus.PLAYING),
        PlayerCommand.PAUSE,
    ),
    OTHER_EPISODE_PAUSED(
        anEpisode(id = "OTHER"),
        anEpisodePlayback(status = PlaybackStatus.PAUSED),
        PlayerCommand.PLAY,
    ),
    EPISODE_WHILE_STATION_PLAYS(anEpisode(), anActivePlayback(), PlayerCommand.PLAY),
}
