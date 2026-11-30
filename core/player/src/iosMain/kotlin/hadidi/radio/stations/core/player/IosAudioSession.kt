package hadidi.radio.stations.core.player

import co.touchlab.kermit.Logger
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCObjectVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.AVAudioSessionSetActiveOptionNotifyOthersOnDeactivation
import platform.AVFAudio.setActive
import platform.Foundation.NSError
import platform.Foundation.NSNumber
import platform.MediaPlayer.MPChangePlaybackPositionCommandEvent
import platform.MediaPlayer.MPMediaItemPropertyArtist
import platform.MediaPlayer.MPMediaItemPropertyPlaybackDuration
import platform.MediaPlayer.MPMediaItemPropertyTitle
import platform.MediaPlayer.MPNowPlayingInfoCenter
import platform.MediaPlayer.MPNowPlayingInfoPropertyElapsedPlaybackTime
import platform.MediaPlayer.MPNowPlayingInfoPropertyIsLiveStream
import platform.MediaPlayer.MPNowPlayingInfoPropertyPlaybackRate
import platform.MediaPlayer.MPRemoteCommand
import platform.MediaPlayer.MPRemoteCommandCenter
import platform.MediaPlayer.MPRemoteCommandEvent
import platform.MediaPlayer.MPRemoteCommandHandlerStatus
import platform.MediaPlayer.MPRemoteCommandHandlerStatusCommandFailed
import platform.MediaPlayer.MPRemoteCommandHandlerStatusSuccess
import platform.MediaPlayer.MPSkipIntervalCommandEvent
import kotlin.time.DurationUnit

/**
 * Background audio, lock screen "Now Playing" information and remote commands (headphones,
 * Control Center, CarPlay). Requires the `audio` UIBackgroundModes entry in the app Info.plist.
 * Seek commands are only enabled for replays: a live stream has no position.
 */
@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
internal class IosAudioSession(
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onSkip: (offsetSeconds: Double) -> Unit,
    onSeek: (positionSeconds: Double) -> Unit,
) {

    private val commandCenter = MPRemoteCommandCenter.sharedCommandCenter()

    private var nowPlaying: Map<Any?, Any?> = emptyMap()

    private val registeredTargets = mutableListOf<Pair<MPRemoteCommand, Any>>()

    init {
        register(commandCenter.playCommand) {
            onPlay()
            MPRemoteCommandHandlerStatusSuccess
        }
        register(commandCenter.pauseCommand) {
            onPause()
            MPRemoteCommandHandlerStatusSuccess
        }
        commandCenter.skipForwardCommand.preferredIntervals = listOf(NSNumber(double = SKIP_INTERVAL_SECONDS))
        register(commandCenter.skipForwardCommand) { event ->
            onSkip((event as? MPSkipIntervalCommandEvent)?.interval ?: SKIP_INTERVAL_SECONDS)
            MPRemoteCommandHandlerStatusSuccess
        }
        commandCenter.skipBackwardCommand.preferredIntervals = listOf(NSNumber(double = SKIP_INTERVAL_SECONDS))
        register(commandCenter.skipBackwardCommand) { event ->
            onSkip(-((event as? MPSkipIntervalCommandEvent)?.interval ?: SKIP_INTERVAL_SECONDS))
            MPRemoteCommandHandlerStatusSuccess
        }
        register(commandCenter.changePlaybackPositionCommand) { event ->
            val positionEvent = event as? MPChangePlaybackPositionCommandEvent
            if (positionEvent == null) {
                MPRemoteCommandHandlerStatusCommandFailed
            } else {
                onSeek(positionEvent.positionTime)
                MPRemoteCommandHandlerStatusSuccess
            }
        }
        enableSeekCommands(enabled = false)
    }

    /** `false` when iOS refuses the session (during a phone call, for instance): nothing would be heard. */
    fun activate(): Boolean = memScoped {
        val error = alloc<ObjCObjectVar<NSError?>>()
        val session = AVAudioSession.sharedInstance()
        val activated = session.setCategory(AVAudioSessionCategoryPlayback, error = error.ptr) &&
            session.setActive(true, error = error.ptr)
        if (!activated) logger.e { "Audio session activation failed: ${error.value?.localizedDescription}" }
        activated
    }

    /** Lets the audio an app was playing before (music, podcast) resume. */
    fun deactivate() = memScoped {
        val error = alloc<ObjCObjectVar<NSError?>>()
        val deactivated = AVAudioSession.sharedInstance().setActive(
            active = false,
            withOptions = AVAudioSessionSetActiveOptionNotifyOthersOnDeactivation,
            error = error.ptr,
        )
        if (!deactivated) logger.w { "Audio session deactivation failed: ${error.value?.localizedDescription}" }
    }

    fun publishNowPlaying(media: AudioMedia) {
        enableSeekCommands(enabled = !media.isLive)
        nowPlaying = buildMap {
            put(MPMediaItemPropertyTitle, media.title)
            media.subtitle?.let { subtitle -> put(MPMediaItemPropertyArtist, subtitle) }
            put(MPNowPlayingInfoPropertyIsLiveStream, media.isLive)
        }
        MPNowPlayingInfoCenter.defaultCenter().nowPlayingInfo = nowPlaying
    }

    /** iOS extrapolates the elapsed time from the rate: it only needs updates on state changes. */
    fun publishPlaybackState(progress: AudioProgress?, isPlaying: Boolean) {
        if (nowPlaying.isEmpty()) return
        nowPlaying = nowPlaying + buildMap {
            put(MPNowPlayingInfoPropertyPlaybackRate, if (isPlaying) 1.0 else 0.0)
            progress?.let {
                put(MPNowPlayingInfoPropertyElapsedPlaybackTime, it.positionMillis / MILLIS_IN_SECOND)
                put(MPMediaItemPropertyPlaybackDuration, it.durationMillis / MILLIS_IN_SECOND)
            }
        }
        MPNowPlayingInfoCenter.defaultCenter().nowPlayingInfo = nowPlaying
    }

    /** Removes the handlers from the shared command center, which would otherwise keep the player alive. */
    fun release() {
        registeredTargets.forEach { (command, target) -> command.removeTarget(target) }
        registeredTargets.clear()
    }

    private fun register(command: MPRemoteCommand, handler: (MPRemoteCommandEvent?) -> MPRemoteCommandHandlerStatus) {
        registeredTargets += command to command.addTargetWithHandler(handler)
    }

    fun clearNowPlaying() {
        enableSeekCommands(enabled = false)
        nowPlaying = emptyMap()
        MPNowPlayingInfoCenter.defaultCenter().nowPlayingInfo = null
    }

    private fun enableSeekCommands(enabled: Boolean) {
        commandCenter.skipForwardCommand.enabled = enabled
        commandCenter.skipBackwardCommand.enabled = enabled
        commandCenter.changePlaybackPositionCommand.enabled = enabled
    }
}

private val SKIP_INTERVAL_SECONDS = SystemControls.SEEK_STEP.toDouble(DurationUnit.SECONDS)
private const val MILLIS_IN_SECOND = 1_000.0

private val logger = Logger.withTag("IosAudioSession")
