package hadidi.radio.stations.core.player

import co.touchlab.kermit.Logger
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerItem
import platform.AVFoundation.AVPlayerItemStatusFailed
import platform.AVFoundation.AVPlayerItemStatusReadyToPlay
import platform.AVFoundation.AVPlayerStatusFailed
import platform.AVFoundation.AVPlayerTimeControlStatusPlaying
import platform.AVFoundation.AVPlayerTimeControlStatusWaitingToPlayAtSpecifiedRate
import platform.AVFoundation.currentItem
import platform.AVFoundation.currentTime
import platform.AVFoundation.duration
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.AVFoundation.replaceCurrentItemWithPlayerItem
import platform.AVFoundation.seekToTime
import platform.AVFoundation.timeControlStatus
import platform.CoreMedia.CMTimeGetSeconds
import platform.CoreMedia.CMTimeMakeWithSeconds
import platform.Foundation.NSURL
import kotlin.time.Duration.Companion.milliseconds

/**
 * AVFoundation implementation. Kotlin/Native cannot override the Key-Value Observing callback
 * (it is an Objective-C category method), so the player is sampled on the main thread while it plays
 * or buffers: status and position are read every [SAMPLING_PERIOD]. Paused, failed or finished, nothing
 * changes until the next command, which samples again. Notifications, which are block based and therefore
 * usable from Kotlin, report what sampling cannot see: a failure after the stream started (network loss)
 * and the real end of an episode.
 */
@OptIn(ExperimentalForeignApi::class)
internal class AvAudioPlayer : AudioPlayer {

    private val player = AVPlayer()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private var sampling: Job? = null

    private var loadedMedia: AudioMedia? = null

    /** Seek requested by [play], applied once the item is ready: AVPlayer may drop a seek on an item still loading. */
    private var pendingStartMillis: Long? = null

    /** Start asked for the loaded item: where to reload it if it fails before any position is known. */
    private var requestedStartMillis: Long = 0

    private var itemFailed = false

    private var itemEnded = false

    private val itemEvents = PlayerItemEvents(
        onFailed = { error ->
            logger.w { "Playback of ${loadedMedia?.url} stopped: ${error?.localizedDescription}" }
            itemFailed = true
            sample(forcePublish = true)
        },
        onEnded = {
            itemEnded = true
            sample(forcePublish = true)
        },
    )

    private val audioSession = IosAudioSession(
        onPlay = ::onRemotePlay,
        onPause = ::pause,
        onSkip = { offsetSeconds ->
            state.value.progress?.let { seekTo(it.positionMillis + (offsetSeconds * MILLIS_PER_SECOND).toLong()) }
        },
        onSeek = { positionSeconds -> seekTo((positionSeconds * MILLIS_PER_SECOND).toLong()) },
    )

    private val mutableState = MutableStateFlow(AudioPlayerState.Idle)
    override val state: StateFlow<AudioPlayerState> = mutableState.asStateFlow()

    override fun play(media: AudioMedia, startPositionMillis: Long) {
        val url = NSURL.URLWithString(media.url)
        if (url == null) {
            logger.e { "Invalid stream URL: ${media.url}" }
            failBeforeLoading(media)
            return
        }
        val item = AVPlayerItem(uRL = url)
        itemFailed = false
        itemEnded = false
        itemEvents.observe(item)
        loadedMedia = media
        pendingStartMillis = startPositionMillis.takeIf { !media.isLive && it > 0 }
        requestedStartMillis = if (media.isLive) 0 else startPositionMillis
        if (!audioSession.activate()) {
            failBeforeLoading(media)
            return
        }
        player.replaceCurrentItemWithPlayerItem(item)
        player.play()
        mutableState.value = AudioPlayerState(mediaId = media.id, status = AudioPlayerStatus.BUFFERING, progress = null)
        audioSession.publishNowPlaying(media)
        startSampling()
    }

    override fun pause() {
        player.pause()
        sample(forcePublish = true)
    }

    override fun resume() {
        val media = loadedMedia
        when {
            // A dead item never recovers: reload it where it stopped.
            isItemDead() && media != null -> play(media, state.value.progress?.positionMillis ?: requestedStartMillis)

            itemEnded -> {
                seekTo(0)
                player.play()
            }

            else -> player.play()
        }
        startSampling()
        sample(forcePublish = true)
    }

    override fun seekTo(positionMillis: Long) {
        itemEnded = false
        // The lock screen extrapolates from the last published position: a seek must always republish it,
        // once more when it lands, since a paused player is no longer sampled.
        player.seekToTime(
            CMTimeMakeWithSeconds(positionMillis / MILLIS_PER_SECOND, preferredTimescale = TIMESCALE),
        ) { _ ->
            scope.launch { sample(forcePublish = true) }
        }
        sample(forcePublish = true)
    }

    override fun stop() {
        stopSampling()
        itemEvents.clear()
        loadedMedia = null
        pendingStartMillis = null
        requestedStartMillis = 0
        player.pause()
        player.replaceCurrentItemWithPlayerItem(null)
        audioSession.clearNowPlaying()
        audioSession.deactivate()
        mutableState.value = AudioPlayerState.Idle
    }

    override fun release() {
        stop()
        audioSession.release()
        scope.cancel()
    }

    private fun failBeforeLoading(media: AudioMedia) {
        stop()
        mutableState.value = AudioPlayerState(mediaId = media.id, status = AudioPlayerStatus.FAILED, progress = null)
    }

    private fun onRemotePlay() {
        val media = loadedMedia
        val isPaused = state.value.status != AudioPlayerStatus.PLAYING
        if (media != null && SystemControls.reconnectsToLiveEdge(media.isLive, isPaused)) play(media) else resume()
    }

    /** Failed after the start (notification) or while loading (item status): either way it never recovers. */
    private fun isItemDead(): Boolean = itemFailed || player.currentItem?.status == AVPlayerItemStatusFailed

    private fun stopSampling() {
        sampling?.cancel()
        sampling = null
    }

    private fun startSampling() {
        if (loadedMedia == null || sampling?.isActive == true) return
        sampling = scope.launch {
            while (isActive) {
                sample()
                delay(SAMPLING_PERIOD)
            }
        }
    }

    private fun sample(forcePublish: Boolean = false) {
        // Nothing loaded: play() or stop() already published the state (an early failure must stay visible).
        val media = loadedMedia ?: return
        applyPendingStart()
        val previousStatus = mutableState.value.status
        val status = readStatus()
        // A failure after the start is already logged with its cause by the item notification.
        if (status == AudioPlayerStatus.FAILED && previousStatus != status && !itemFailed) {
            val error = player.currentItem?.error ?: player.error
            logger.w { "Playback of ${media.url} failed: ${error?.localizedDescription}" }
        }
        val progress = player.readProgress(isLive = media.isLive)
        mutableState.value = AudioPlayerState(mediaId = media.id, status = status, progress = progress)
        if (forcePublish || previousStatus != status) {
            audioSession.publishPlaybackState(progress = progress, isPlaying = status == AudioPlayerStatus.PLAYING)
        }
        // Paused, failed or finished, nothing changes until the next command, which samples again. An item still
        // loading is sampled until it is ready, so that a pause during loading still gets its position.
        val isLoading = player.currentItem?.status != AVPlayerItemStatusReadyToPlay
        val isSettled = status == AudioPlayerStatus.FAILED || status == AudioPlayerStatus.IDLE ||
            (status == AudioPlayerStatus.PAUSED && !isLoading)
        if (isSettled) stopSampling()
    }

    private fun applyPendingStart() {
        val startMillis = pendingStartMillis ?: return
        if (player.currentItem?.status != AVPlayerItemStatusReadyToPlay) return
        pendingStartMillis = null
        player.seekToTime(CMTimeMakeWithSeconds(startMillis / MILLIS_PER_SECOND, preferredTimescale = TIMESCALE))
    }

    private fun readStatus(): AudioPlayerStatus {
        val item = player.currentItem
        return when {
            item == null -> AudioPlayerStatus.IDLE
            itemFailed || item.status == AVPlayerItemStatusFailed || player.status == AVPlayerStatusFailed -> AudioPlayerStatus.FAILED
            itemEnded -> AudioPlayerStatus.IDLE
            player.timeControlStatus == AVPlayerTimeControlStatusPlaying -> AudioPlayerStatus.PLAYING
            player.timeControlStatus == AVPlayerTimeControlStatusWaitingToPlayAtSpecifiedRate -> AudioPlayerStatus.BUFFERING
            else -> AudioPlayerStatus.PAUSED
        }
    }
}
private val SAMPLING_PERIOD = 250.milliseconds
private const val MILLIS_PER_SECOND = 1_000.0
private const val TIMESCALE = 1_000

/** `null` for a live stream or while the duration of the item is still unknown. */
@OptIn(ExperimentalForeignApi::class)
private fun AVPlayer.readProgress(isLive: Boolean): AudioProgress? {
    val item = currentItem?.takeIf { !isLive }
    val durationSeconds = item?.let { CMTimeGetSeconds(it.duration) }
        ?.takeIf { seconds -> seconds.isFinite() && seconds > 0.0 }
        ?: return null
    val positionSeconds = CMTimeGetSeconds(currentTime()).coerceIn(0.0, durationSeconds)
    return AudioProgress(
        positionMillis = (positionSeconds * MILLIS_PER_SECOND).toLong(),
        durationMillis = (durationSeconds * MILLIS_PER_SECOND).toLong(),
    )
}

private val logger = Logger.withTag("AvAudioPlayer")
