package hadidi.radio.stations.core.data

import co.touchlab.kermit.Logger
import hadidi.radio.stations.core.data.mapper.AudioMediaMapper
import hadidi.radio.stations.core.data.mapper.PlaybackProgressMapper
import hadidi.radio.stations.core.data.mapper.PlaybackStatusMapper
import hadidi.radio.stations.core.domain.model.Episode
import hadidi.radio.stations.core.domain.model.Playable
import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.model.PlaybackStatus
import hadidi.radio.stations.core.domain.repository.PlayerRepository
import hadidi.radio.stations.core.player.AudioPlayer
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.retryWhen
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * The native players only know about audio URLs: this repository remembers which [Playable] is loaded
 * so that the domain can reason about stations and episodes. It must be a single instance (see DataModule).
 */
internal class PlayerRepositoryImpl(
    private val audioPlayer: AudioPlayer,
    private val audioMediaMapper: AudioMediaMapper,
    private val playbackStatusMapper: PlaybackStatusMapper,
    private val playbackProgressMapper: PlaybackProgressMapper,
) : PlayerRepository {

    private val loaded = MutableStateFlow<LoadedMedia?>(null)

    override fun observePlayback(): Flow<Playback> = combine(loaded, audioPlayer.state) { media, state ->
        when {
            media == null -> Playback.Idle

            // The player still describes the previous media: the new one is loading.
            state.mediaId != media.id -> Playback.Active(media.playable, PlaybackStatus.BUFFERING, progress = null)

            else -> Playback.Active(
                playable = media.playable,
                status = playbackStatusMapper.map(state.status),
                progress = state.progress?.takeIf { media.playable is Episode }?.let(playbackProgressMapper::map),
            )
        }
    }.retryWhen { cause, _ ->
        // Screens and the resume recorder follow this flow for the whole session: it must outlive a failure.
        logger.e(cause) { "Playback state could not be read" }
        emit(Playback.Idle)
        delay(PLAYBACK_RETRY_DELAY)
        true
    }

    override fun play(playable: Playable, startAt: Duration) {
        val media = audioMediaMapper.map(playable)
        loaded.value = LoadedMedia(playable = playable, id = media.id)
        audioPlayer.play(media, startPositionMillis = startAt.inWholeMilliseconds)
    }

    override fun pause() = audioPlayer.pause()

    override fun resume() = audioPlayer.resume()

    override fun seekTo(position: Duration) = audioPlayer.seekTo(position.inWholeMilliseconds)

    override fun stop() {
        loaded.value = null
        audioPlayer.stop()
    }
}

private data class LoadedMedia(val playable: Playable, val id: String)

internal val PLAYBACK_RETRY_DELAY = 1.seconds

private val logger = Logger.withTag("PlayerRepository")
