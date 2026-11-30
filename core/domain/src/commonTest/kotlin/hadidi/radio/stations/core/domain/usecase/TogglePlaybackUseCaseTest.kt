package hadidi.radio.stations.core.domain.usecase

import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.model.PlaybackProgress
import hadidi.radio.stations.core.domain.model.PlaybackStatus
import hadidi.radio.stations.core.testing.FakePlayerRepository
import hadidi.radio.stations.core.testing.FakeResumePointsRepository
import hadidi.radio.stations.core.testing.aResumePoint
import hadidi.radio.stations.core.testing.anActivePlayback
import hadidi.radio.stations.core.testing.anEpisode
import hadidi.radio.stations.core.testing.anEpisodePlayback
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.result.shouldBeSuccess
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

class TogglePlaybackUseCaseTest :
    FunSpec({

        isolationMode = IsolationMode.InstancePerRoot

        val playerRepository = FakePlayerRepository()
        val resumePointsRepository = FakeResumePointsRepository()

        val togglePlaybackUseCase = TogglePlaybackUseCase(
            playerRepository = playerRepository,
            resumePointsRepository = resumePointsRepository,
            playerCommands = PlayerCommands(),
        )

        TogglePlaybackScenario.entries.forEach { scenario ->
            test(
                "Given playback ${scenario.name}, When the play/pause button is pressed, Then the player receives ${scenario.expected}",
            ) {
                playerRepository.playback.value = scenario.playback

                togglePlaybackUseCase().shouldBeSuccess()

                playerRepository.verifyOnly(
                    command = scenario.expected,
                    playable = (scenario.playback as? Playback.Active)?.playable,
                    startAt = scenario.expectedStart,
                )
            }
        }

        test("Given a replay that failed before playing, When play is pressed, Then it reloads at its resume point") {
            playerRepository.playback.value = Playback.Active(
                playable = anEpisode(),
                status = PlaybackStatus.ERROR,
                progress = null,
            )
            resumePointsRepository.save(aResumePoint(episodeId = "EPISODE_1", position = 20.minutes))

            togglePlaybackUseCase().shouldBeSuccess()

            playerRepository.verifyOnly(PlayerCommand.PLAY, anEpisode(), startAt = 20.minutes)
        }

        test(
            "Given a replay that failed after playing, When play is pressed, Then its last position wins over the saved one",
        ) {
            playerRepository.playback.value = Playback.Active(
                playable = anEpisode(),
                status = PlaybackStatus.ERROR,
                progress = PlaybackProgress(position = 25.minutes, duration = 50.minutes),
            )
            resumePointsRepository.save(aResumePoint(episodeId = "EPISODE_1", position = 20.minutes))

            togglePlaybackUseCase().shouldBeSuccess()

            playerRepository.verifyOnly(PlayerCommand.PLAY, anEpisode(), startAt = 25.minutes)
        }
    })

private enum class TogglePlaybackScenario(
    val playback: Playback,
    val expected: PlayerCommand,
    val expectedStart: Duration = Duration.ZERO,
) {
    IDLE(Playback.Idle, PlayerCommand.NONE),
    STATION_PLAYING(anActivePlayback(status = PlaybackStatus.PLAYING), PlayerCommand.PAUSE),
    STATION_BUFFERING(anActivePlayback(status = PlaybackStatus.BUFFERING), PlayerCommand.PAUSE),
    STATION_PAUSED(anActivePlayback(status = PlaybackStatus.PAUSED), PlayerCommand.PLAY),
    STATION_IN_ERROR(anActivePlayback(status = PlaybackStatus.ERROR), PlayerCommand.PLAY),
    EPISODE_PLAYING(anEpisodePlayback(status = PlaybackStatus.PLAYING), PlayerCommand.PAUSE),
    EPISODE_PAUSED(anEpisodePlayback(status = PlaybackStatus.PAUSED), PlayerCommand.RESUME),
    EPISODE_IN_ERROR_RELOADS_WHERE_IT_STOPPED(
        anEpisodePlayback(status = PlaybackStatus.ERROR, position = 40.minutes, duration = 50.minutes),
        PlayerCommand.PLAY,
        expectedStart = 40.minutes,
    ),
}
