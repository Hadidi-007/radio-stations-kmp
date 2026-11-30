package hadidi.radio.stations.core.player

import kotlinx.coroutines.flow.StateFlow

/**
 * Project facing abstraction over the native audio stacks (Media3 on Android, AVFoundation on iOS).
 * Implementations are single instances: they own the native player and its media session.
 */
interface AudioPlayer {

    /** Status and position are published together, with the media they describe, in a single update. */
    val state: StateFlow<AudioPlayerState>

    /** Loads [media] and starts it at [startPositionMillis] (ignored for a live stream). */
    fun play(media: AudioMedia, startPositionMillis: Long = 0)

    fun pause()

    fun resume()

    fun seekTo(positionMillis: Long)

    fun stop()

    /** Frees the native player for good: called when the dependency graph is closed. */
    fun release()
}

data class AudioMedia(val id: String, val title: String, val subtitle: String?, val url: String, val isLive: Boolean)

data class AudioProgress(val positionMillis: Long, val durationMillis: Long)

data class AudioPlayerState(
    val mediaId: String?,
    val status: AudioPlayerStatus,
    /** `null` while nothing seekable is loaded (live streams). */
    val progress: AudioProgress?,
) {
    companion object {
        val Idle = AudioPlayerState(mediaId = null, status = AudioPlayerStatus.IDLE, progress = null)
    }
}

enum class AudioPlayerStatus {
    IDLE,
    BUFFERING,
    PLAYING,
    PAUSED,
    FAILED,
}
