package hadidi.radio.stations.core.domain.usecase

import hadidi.radio.stations.core.domain.model.Episode
import hadidi.radio.stations.core.domain.model.EpisodeId
import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.model.PlaybackStatus
import hadidi.radio.stations.core.domain.model.buildResumePoint
import hadidi.radio.stations.core.domain.repository.PlayerRepository
import hadidi.radio.stations.core.domain.repository.ResumePointsRepository
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Follows the player for as long as the application lives and saves where each replay is left:
 * - while it plays, every [SAVE_INTERVAL] of progress, so that at most a few seconds are lost if the app is killed;
 * - as soon as it is paused (by the listener, the lock screen, or the end of the episode);
 * - after a seek while paused;
 * - when the player is closed or loads another item: the last position seen for the replay is final.
 *
 * The first state seen for an episode is never written: the repository already hides the state of the previous
 * media, but a native player can still report 0 until the start position is applied (AVPlayer seeks once ready).
 * A replay heard to the end (or barely started) loses its resume point, see [buildResumePoint].
 * A failed write is ignored: losing a resume point must never interrupt the listening.
 */
class RecordResumePointsUseCase internal constructor(
    private val playerRepository: PlayerRepository,
    private val resumePointsRepository: ResumePointsRepository,
) {

    suspend operator fun invoke() {
        var previous: Checkpoint? = null
        var lastSavedPosition: Duration? = null
        playerRepository.observePlayback().collect { playback ->
            val left = previous
            if (left != null && left.episodeId != playback.loadedEpisodeId()) {
                if (left.position != lastSavedPosition) save(left)
                previous = null
            }
            val checkpoint = playback.toCheckpoint() ?: return@collect
            val before = previous
            if (before == null) {
                lastSavedPosition = checkpoint.position
            } else if (checkpoint.isWorthSaving(previous = before, lastSavedPosition)) {
                save(checkpoint)
                lastSavedPosition = checkpoint.position
            }
            previous = checkpoint
        }
    }

    private suspend fun save(checkpoint: Checkpoint) {
        runSuspendCatching {
            val resumePoint = buildResumePoint(checkpoint.episodeId, checkpoint.position, checkpoint.duration)
            if (resumePoint == null) {
                resumePointsRepository.delete(checkpoint.episodeId)
            } else {
                resumePointsRepository.save(resumePoint)
            }
        }
    }
}

/** A replay position the player is sure about: loaded, playing or paused, with a known duration. */
private data class Checkpoint(
    val episodeId: EpisodeId,
    val position: Duration,
    val duration: Duration,
    val isPlaying: Boolean,
)

private fun Playback.toCheckpoint(): Checkpoint? {
    val active = this as? Playback.Active
    val episode = active?.playable as? Episode
    val progress = active?.progress
    val isPlaying = when (active?.status) {
        PlaybackStatus.PLAYING -> true
        PlaybackStatus.PAUSED -> false
        PlaybackStatus.BUFFERING, PlaybackStatus.ERROR, null -> null
    }
    return if (episode != null && progress != null && isPlaying != null) {
        Checkpoint(episode.id, progress.position, progress.duration, isPlaying)
    } else {
        null
    }
}

private fun Playback.loadedEpisodeId(): EpisodeId? = ((this as? Playback.Active)?.playable as? Episode)?.id

/** While playing, every [SAVE_INTERVAL]; while paused, any real move (a seek), whatever its size. */
private fun Checkpoint.isWorthSaving(previous: Checkpoint, lastSavedPosition: Duration?): Boolean {
    val justPaused = previous.isPlaying && !isPlaying
    val distance = lastSavedPosition?.let { saved -> (position - saved).absoluteValue } ?: return true
    return justPaused || distance >= if (isPlaying) SAVE_INTERVAL else PAUSED_MOVE
}

internal val SAVE_INTERVAL = 5.seconds

/** A paused player does not move: anything above this is a seek (a 5 s skip can land a few ms short of 5 s). */
private val PAUSED_MOVE = 1.seconds
