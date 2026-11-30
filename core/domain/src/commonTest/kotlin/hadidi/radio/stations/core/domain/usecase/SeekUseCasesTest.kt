package hadidi.radio.stations.core.domain.usecase

import hadidi.radio.stations.core.testing.FakePlayerRepository
import hadidi.radio.stations.core.testing.FakePlayerRepository.Command
import hadidi.radio.stations.core.testing.anActivePlayback
import hadidi.radio.stations.core.testing.anEpisodePlayback
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.result.shouldBeSuccess
import io.kotest.matchers.shouldBe
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class SeekUseCasesTest :
    FunSpec({

        isolationMode = IsolationMode.InstancePerRoot

        val playerRepository = FakePlayerRepository()

        val seekByUseCase = SeekByUseCase(playerRepository = playerRepository, playerCommands = PlayerCommands())
        val seekToUseCase = SeekToUseCase(playerRepository = playerRepository, playerCommands = PlayerCommands())

        SeekByScenario.entries.forEach { scenario ->
            test(
                "Given an episode at ${scenario.position} of 30m, When skipping ${scenario.offset}, Then it seeks to ${scenario.expected}",
            ) {
                playerRepository.playback.value = anEpisodePlayback(position = scenario.position, duration = 30.minutes)

                seekByUseCase(scenario.offset).shouldBeSuccess()

                playerRepository.commands shouldBe listOf(Command.SeekTo(scenario.expected))
            }
        }

        test("Given a live station, When skipping, Then the player is not asked to seek") {
            playerRepository.playback.value = anActivePlayback()

            seekByUseCase(5.seconds).shouldBeSuccess()

            playerRepository.commands.shouldBeEmpty()
        }

        test("Given an episode, When seeking past its end, Then the position is clamped to its duration") {
            playerRepository.playback.value = anEpisodePlayback(duration = 30.minutes)

            seekToUseCase(45.minutes).shouldBeSuccess()

            playerRepository.commands shouldBe listOf(Command.SeekTo(30.minutes))
        }

        test("Given a live station, When seeking, Then the player is not asked to seek") {
            playerRepository.playback.value = anActivePlayback()

            seekToUseCase(1.minutes).shouldBeSuccess()

            playerRepository.commands.shouldBeEmpty()
        }
    })

private enum class SeekByScenario(val position: Duration, val offset: Duration, val expected: Duration) {
    FORWARD(position = 1.minutes, offset = 5.seconds, expected = 65.seconds),
    BACKWARD(position = 1.minutes, offset = (-5).seconds, expected = 55.seconds),
    BACKWARD_NEAR_START(position = 2.seconds, offset = (-5).seconds, expected = Duration.ZERO),
    FORWARD_NEAR_END(position = 30.minutes - 2.seconds, offset = 5.seconds, expected = 30.minutes),
}
