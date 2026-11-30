package hadidi.radio.stations.core.testing

import hadidi.radio.stations.core.domain.model.Episode
import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.model.PlaybackProgress
import hadidi.radio.stations.core.domain.model.PlaybackStatus
import hadidi.radio.stations.core.domain.model.buildEpisode
import hadidi.radio.stations.core.domain.model.buildPlaybackProgress
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

fun anEpisode(
    id: String = "EPISODE_1",
    brandId: String = "FRANCECULTURE",
    title: String = "Le difficile parcours de PMA",
    showTitle: String? = "Carnets de santé",
    audioUrl: String = "https://proxycast.radiofrance.fr/episode-1.mp3",
    durationSeconds: Int = 1_759,
): Episode = requireNotNull(
    buildEpisode(
        id = id,
        brandId = brandId,
        title = title,
        showTitle = showTitle,
        audioUrl = audioUrl,
        durationSeconds = durationSeconds,
    ),
)

fun anEpisodePlayback(
    episode: Episode = anEpisode(),
    status: PlaybackStatus = PlaybackStatus.PLAYING,
    position: Duration = 90.seconds,
    duration: Duration = 30.minutes,
): Playback = Playback.Active(
    playable = episode,
    status = status,
    progress = aPlaybackProgress(position = position, duration = duration),
)

fun aPlaybackProgress(position: Duration = 90.seconds, duration: Duration = 30.minutes): PlaybackProgress =
    requireNotNull(buildPlaybackProgress(position = position, duration = duration))
