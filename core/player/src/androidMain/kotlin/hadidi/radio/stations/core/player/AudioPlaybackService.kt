package hadidi.radio.stations.core.player

import android.app.PendingIntent
import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

/**
 * Hosts the [ExoPlayer] in a foreground service so that audio keeps playing in background
 * and gets the system media notification, lock screen and Bluetooth controls for free.
 */
class AudioPlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()
        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                true,
            )
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .setSeekBackIncrementMs(SystemControls.SEEK_STEP.inWholeMilliseconds)
            .setSeekForwardIncrementMs(SystemControls.SEEK_STEP.inWholeMilliseconds)
            .build()
        val sessionBuilder = MediaSession.Builder(this, LiveEdgePlayer(player))
        launchAppIntent()?.let(sessionBuilder::setSessionActivity)
        mediaSession = sessionBuilder.build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onDestroy() {
        mediaSession?.run {
            player.release()
            release()
        }
        mediaSession = null
        super.onDestroy()
    }

    private fun launchAppIntent(): PendingIntent? = packageManager.getLaunchIntentForPackage(
        packageName,
    )?.let { intent ->
        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }
}

/** System controls call play() directly on the session player: it applies [SystemControls.reconnectsToLiveEdge]. */
private class LiveEdgePlayer(player: Player) : ForwardingPlayer(player) {

    override fun play() {
        val isLive = currentMediaItem?.mediaMetadata?.extras?.getBoolean(EXTRA_IS_LIVE) == true
        val isPaused = playbackState == Player.STATE_READY && !playWhenReady
        if (SystemControls.reconnectsToLiveEdge(isLive, isPaused)) seekToDefaultPosition()
        if (playbackState == Player.STATE_IDLE) prepare()
        super.play()
    }
}

internal const val EXTRA_IS_LIVE = "hadidi.radio.stations.player.IS_LIVE"
