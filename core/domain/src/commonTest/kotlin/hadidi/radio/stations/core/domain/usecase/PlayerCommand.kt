package hadidi.radio.stations.core.domain.usecase

import hadidi.radio.stations.core.domain.model.Playable
import hadidi.radio.stations.core.testing.FakePlayerRepository
import hadidi.radio.stations.core.testing.FakePlayerRepository.Command
import io.kotest.matchers.shouldBe
import kotlin.time.Duration

/** The single command a playback use case is expected to send to the player. */
internal enum class PlayerCommand { PLAY, PAUSE, RESUME, NONE }

/** Checks that [command] was the only call made, and for PLAY that it targeted [playable] (required) at [startAt]. */
internal fun FakePlayerRepository.verifyOnly(
    command: PlayerCommand,
    playable: Playable? = null,
    startAt: Duration = Duration.ZERO,
) {
    when (command) {
        PlayerCommand.PLAY -> commands shouldBe listOf(Command.Play(requireNotNull(playable), startAt))
        PlayerCommand.PAUSE -> commands shouldBe listOf(Command.Pause)
        PlayerCommand.RESUME -> commands shouldBe listOf(Command.Resume)
        PlayerCommand.NONE -> commands shouldBe emptyList()
    }
}
