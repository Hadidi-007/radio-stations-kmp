package hadidi.radio.stations.core.domain.usecase

import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.repository.PlayerRepository
import kotlinx.coroutines.flow.first
import kotlin.time.Duration

/** Moves a replay to [position] (progress bar). Does nothing on a live stream. */
class SeekToUseCase internal constructor(
    private val playerRepository: PlayerRepository,
    private val playerCommands: PlayerCommands,
) {

    suspend operator fun invoke(position: Duration): Result<Unit> = playerCommands.serialized { seekTo(position) }

    private suspend fun seekTo(position: Duration): Result<Unit> = runSuspendCatching {
        val progress = (playerRepository.observePlayback().first() as? Playback.Active)?.progress
            ?: return@runSuspendCatching
        playerRepository.seekTo(position.coerceIn(Duration.ZERO, progress.duration))
    }
}
