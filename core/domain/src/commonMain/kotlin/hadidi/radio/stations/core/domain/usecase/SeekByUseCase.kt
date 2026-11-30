package hadidi.radio.stations.core.domain.usecase

import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.repository.PlayerRepository
import kotlinx.coroutines.flow.first
import kotlin.time.Duration

/** Skips forward (positive [offset]) or backward in a replay. Does nothing on a live stream. */
class SeekByUseCase internal constructor(
    private val playerRepository: PlayerRepository,
    private val playerCommands: PlayerCommands,
) {

    suspend operator fun invoke(offset: Duration): Result<Unit> = playerCommands.serialized { seekBy(offset) }

    private suspend fun seekBy(offset: Duration): Result<Unit> = runSuspendCatching {
        val progress = (playerRepository.observePlayback().first() as? Playback.Active)?.progress
            ?: return@runSuspendCatching
        playerRepository.seekTo((progress.position + offset).coerceIn(Duration.ZERO, progress.duration))
    }
}
