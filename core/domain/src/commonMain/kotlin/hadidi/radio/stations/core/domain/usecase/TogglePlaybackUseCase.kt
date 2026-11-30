package hadidi.radio.stations.core.domain.usecase

import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.model.PlaybackStatus
import hadidi.radio.stations.core.domain.repository.PlayerRepository
import hadidi.radio.stations.core.domain.repository.ResumePointsRepository
import kotlinx.coroutines.flow.first

/** Play/pause button of the player: same rules as [PlayOrPauseUseCase] for the loaded item. */
class TogglePlaybackUseCase internal constructor(
    private val playerRepository: PlayerRepository,
    private val resumePointsRepository: ResumePointsRepository,
    private val playerCommands: PlayerCommands,
) {

    suspend operator fun invoke(): Result<Unit> = playerCommands.serialized { toggle() }

    private suspend fun toggle(): Result<Unit> = runSuspendCatching {
        val playback = playerRepository.observePlayback().first() as? Playback.Active ?: return@runSuspendCatching
        when (playback.status) {
            PlaybackStatus.BUFFERING,
            PlaybackStatus.PLAYING,
            -> playerRepository.pause()

            PlaybackStatus.PAUSED,
            PlaybackStatus.ERROR,
            -> if (playback.isResumable()) {
                playerRepository.resume()
            } else {
                playerRepository.play(
                    playback.playable,
                    startAt = playback.retryPosition() ?: resumePointsRepository.savedPositionOf(playback.playable),
                )
            }
        }
    }
}
