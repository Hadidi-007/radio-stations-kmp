package hadidi.radio.stations.core.player

import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import co.touchlab.kermit.Logger
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.Executor

/**
 * Drives the [AudioPlaybackService] through a [MediaController]. The controller is connected lazily
 * on the first command so that the service only starts once the user actually listens to something.
 * Media3 does not push position updates: while a replay plays, the position is read periodically.
 */
internal class Media3AudioPlayer(private val context: Context) : AudioPlayer {

    private val mainExecutor = Executor { command -> Handler(Looper.getMainLooper()).post(command) }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val mutableState = MutableStateFlow(AudioPlayerState.Idle)
    override val state: StateFlow<AudioPlayerState> = mutableState.asStateFlow()

    private var loadedMedia: AudioMedia? = null
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var progressTicker: Job? = null

    private val playerListener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            publishState(player)
            if (player.isPlaying) startProgressTicker(player) else stopProgressTicker()
        }

        override fun onPlayerError(error: PlaybackException) {
            logger.w(error) { "Playback of ${loadedMedia?.url} failed: ${error.errorCodeName}" }
        }
    }

    override fun play(media: AudioMedia, startPositionMillis: Long) {
        loadedMedia = media
        // The ticker of the previous media must not publish its position under the new one.
        stopProgressTicker()
        mutableState.value = AudioPlayerState(mediaId = media.id, status = AudioPlayerStatus.BUFFERING, progress = null)
        withController { controller ->
            controller.setMediaItem(media.toMediaItem(), if (media.isLive) 0 else startPositionMillis)
            controller.prepare()
            controller.play()
        }
    }

    override fun pause() = withController { controller -> controller.pause() }

    override fun resume() = withController { controller ->
        if (controller.playbackState == Player.STATE_ENDED) controller.seekTo(0)
        controller.play()
    }

    override fun seekTo(positionMillis: Long) = withController { controller ->
        // ExoPlayer keeps playWhenReady at the end of an item: without this, seeking a finished
        // episode would start it again, while iOS (and the UI, which shows it paused) expect a pause.
        if (controller.playbackState == Player.STATE_ENDED) controller.pause()
        controller.seekTo(positionMillis)
        publishState(controller)
    }

    /**
     * Also releases the controller: the service is then unbound and destroyed with its ExoPlayer, its notification
     * goes away, and the next command connects again.
     */
    override fun stop() {
        loadedMedia = null
        stopProgressTicker()
        mutableState.value = AudioPlayerState.Idle
        val future = controllerFuture ?: return
        controllerFuture = null
        future.addListener(
            {
                runCatching { future.get() }.onSuccess { controller ->
                    controller.removeListener(playerListener)
                    controller.stop()
                    controller.clearMediaItems()
                }
                MediaController.releaseFuture(future)
            },
            mainExecutor,
        )
    }

    override fun release() {
        stop()
        scope.cancel()
    }

    /** The media id comes from the native player: status and position always describe what it really holds. */
    private fun publishState(player: Player) {
        val duration = player.duration
        mutableState.value = AudioPlayerState(
            mediaId = player.currentMediaItem?.mediaId,
            status = player.toAudioPlayerStatus(),
            progress = if (loadedMedia?.isLive != false || duration == C.TIME_UNSET) {
                null
            } else {
                AudioProgress(positionMillis = player.currentPosition.coerceIn(0, duration), durationMillis = duration)
            },
        )
    }

    private fun startProgressTicker(player: Player) {
        if (loadedMedia?.isLive != false || progressTicker?.isActive == true) return
        progressTicker = scope.launch {
            while (isActive) {
                publishState(player)
                delay(PROGRESS_REFRESH_MILLIS)
            }
        }
    }

    private fun stopProgressTicker() {
        progressTicker?.cancel()
        progressTicker = null
    }

    private fun withController(command: (MediaController) -> Unit) {
        val future = controllerFuture ?: connectController().also { controllerFuture = it }
        future.addListener(
            {
                runCatching { future.get() }
                    .onSuccess(command)
                    .onFailure { error ->
                        logger.e(error) { "Could not connect to the playback service" }
                        controllerFuture = null
                        mutableState.update { state -> state.copy(status = AudioPlayerStatus.FAILED) }
                    }
            },
            mainExecutor,
        )
    }

    private fun connectController(): ListenableFuture<MediaController> {
        val sessionToken = SessionToken(context, ComponentName(context, AudioPlaybackService::class.java))
        lateinit var future: ListenableFuture<MediaController>
        val listener = object : MediaController.Listener {
            override fun onDisconnected(controller: MediaController) {
                // After stop(), the future is no longer the current one: only an unexpected loss is reported.
                if (controllerFuture !== future) return
                logger.w { "Disconnected from the playback service" }
                controllerFuture = null
                stopProgressTicker()
                // A loaded media is reported as failed: the listener can retry, which connects again.
                if (mutableState.value.mediaId != null) {
                    mutableState.update { state -> state.copy(status = AudioPlayerStatus.FAILED) }
                }
            }
        }
        future = MediaController.Builder(context, sessionToken).setListener(listener).buildAsync()
        future.addListener(
            { runCatching { future.get() }.onSuccess { controller -> controller.addListener(playerListener) } },
            mainExecutor,
        )
        return future
    }
}

private const val PROGRESS_REFRESH_MILLIS = 500L

private val logger = Logger.withTag("Media3AudioPlayer")

private fun AudioMedia.toMediaItem(): MediaItem = MediaItem.Builder()
    .setMediaId(id)
    .setUri(url)
    .setMediaMetadata(
        MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(subtitle)
            .setIsPlayable(true)
            .setExtras(Bundle().apply { putBoolean(EXTRA_IS_LIVE, isLive) })
            .setIsBrowsable(false)
            .build(),
    )
    .build()

private fun Player.toAudioPlayerStatus(): AudioPlayerStatus = when {
    playerError != null -> AudioPlayerStatus.FAILED
    isPlaying -> AudioPlayerStatus.PLAYING
    playbackState == Player.STATE_BUFFERING && playWhenReady -> AudioPlayerStatus.BUFFERING
    playbackState == Player.STATE_IDLE || playbackState == Player.STATE_ENDED -> AudioPlayerStatus.IDLE
    else -> AudioPlayerStatus.PAUSED
}
