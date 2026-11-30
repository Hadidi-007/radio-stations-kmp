package hadidi.radio.stations.core.domain.usecase

import hadidi.radio.stations.core.domain.repository.PlayerRepository

class StopPlaybackUseCase internal constructor(
    private val playerRepository: PlayerRepository,
    private val playerCommands: PlayerCommands,
) {

    /** Queued like the other commands: a play still waiting on the database cannot land after the player is closed. */
    suspend operator fun invoke(): Result<Unit> = playerCommands.serialized {
        runSuspendCatching { playerRepository.stop() }
    }
}
