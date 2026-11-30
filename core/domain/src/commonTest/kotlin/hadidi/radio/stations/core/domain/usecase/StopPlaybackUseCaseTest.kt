package hadidi.radio.stations.core.domain.usecase

import hadidi.radio.stations.core.testing.FakePlayerRepository
import hadidi.radio.stations.core.testing.FakePlayerRepository.Command
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.result.shouldBeFailure
import io.kotest.matchers.result.shouldBeSuccess
import io.kotest.matchers.shouldBe

class StopPlaybackUseCaseTest :
    FunSpec({

        isolationMode = IsolationMode.InstancePerRoot

        val playerRepository = FakePlayerRepository()

        val stopPlaybackUseCase = StopPlaybackUseCase(
            playerRepository = playerRepository,
            playerCommands = PlayerCommands(),
        )

        test("Given a player, When stopping, Then the player is stopped") {
            stopPlaybackUseCase().shouldBeSuccess()
            playerRepository.commands shouldBe listOf(Command.Stop)
        }

        test("Given the player fails, When stopping, Then return a failure instead of throwing") {
            playerRepository.failure = IllegalStateException("player")
            stopPlaybackUseCase().shouldBeFailure()
        }
    })
