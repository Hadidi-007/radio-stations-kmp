package hadidi.radio.stations.core.player

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** The JVM target only exists to run unit tests: there is no audio stack to drive there. */
internal class NoOpAudioPlayer : AudioPlayer {

    private val mutableState = MutableStateFlow(AudioPlayerState.Idle)

    override val state: StateFlow<AudioPlayerState> = mutableState.asStateFlow()

    override fun play(media: AudioMedia, startPositionMillis: Long) {
        mutableState.value = AudioPlayerState(mediaId = media.id, status = AudioPlayerStatus.PLAYING, progress = null)
    }

    override fun pause() {
        mutableState.update { state -> state.copy(status = AudioPlayerStatus.PAUSED) }
    }

    override fun resume() {
        mutableState.update { state -> state.copy(status = AudioPlayerStatus.PLAYING) }
    }

    override fun seekTo(positionMillis: Long) = Unit

    override fun stop() {
        mutableState.value = AudioPlayerState.Idle
    }

    override fun release() = stop()
}
