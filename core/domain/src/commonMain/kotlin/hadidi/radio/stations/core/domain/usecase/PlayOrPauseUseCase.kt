package hadidi.radio.stations.core.domain.usecase

import hadidi.radio.stations.core.domain.model.Episode
import hadidi.radio.stations.core.domain.model.Playable
import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.model.PlaybackStatus
import hadidi.radio.stations.core.domain.model.Station
import hadidi.radio.stations.core.domain.model.isOnAir
import hadidi.radio.stations.core.domain.model.isSameItemAs
import hadidi.radio.stations.core.domain.repository.PlayerRepository
import hadidi.radio.stations.core.domain.repository.ResumePointsRepository
import kotlinx.coroutines.flow.first
import kotlin.time.Duration

/**
 * What happens when the listener taps a station or an episode:
 * - the item already on air is paused;
 * - a paused replay resumes where it stopped;
 * - a replay in error is reloaded where it stopped, or at its resume point if it failed before playing;
 * - another replay starts where the listener left it last time (its resume point), or from the beginning;
 * - a live stream (even paused) is always restarted, so that the listener gets back to the live edge
 *   instead of a stale buffer.
 */
class PlayOrPauseUseCase internal constructor(
    private val playerRepository: PlayerRepository,
    private val resumePointsRepository: ResumePointsRepository,
    private val playerCommands: PlayerCommands,
) {

    suspend operator fun invoke(playable: Playable): Result<Unit> = playerCommands.serialized { play(playable) }

    private suspend fun play(playable: Playable): Result<Unit> = runSuspendCatching {
        val playback = playerRepository.observePlayback().first()
        val isLoaded = playback is Playback.Active && playback.playable.isSameItemAs(playable)
        when {
            isLoaded && playback.isOnAir() -> playerRepository.pause()

            isLoaded && playback.isResumable() -> playerRepository.resume()

            isLoaded -> playerRepository.play(
                playable,
                startAt = playback.retryPosition() ?: resumePointsRepository.savedPositionOf(playable),
            )

            else -> playerRepository.play(playable, startAt = resumePointsRepository.savedPositionOf(playable))
        }
    }
}

internal fun Playback.isResumable(): Boolean = this is Playback.Active &&
    status == PlaybackStatus.PAUSED &&
    when (playable) {
        is Episode -> true
        is Station -> false
    }

/**
 * Where to reload a replay that failed after playing: its last known position. `null` when the player never
 * knew a position (a load that failed straight away), and for a live stream.
 */
internal fun Playback.retryPosition(): Duration? = (this as? Playback.Active)
    ?.takeIf { status == PlaybackStatus.ERROR && playable is Episode }
    ?.progress
    ?.position

/**
 * Where [playable] starts when nothing better is known: its resume point for a replay, the live edge for a station.
 * An unreadable resume point must not prevent listening: the replay then starts from the beginning.
 */
internal suspend fun ResumePointsRepository.savedPositionOf(playable: Playable): Duration = when (playable) {
    is Station -> Duration.ZERO
    is Episode -> runSuspendCatching { getResumePoint(playable.id) }.getOrNull()?.position ?: Duration.ZERO
}
