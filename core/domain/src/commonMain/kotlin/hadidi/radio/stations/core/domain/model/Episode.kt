package hadidi.radio.stations.core.domain.model

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * A replay of a past broadcast: a finite audio file the listener can seek in.
 * Instances can only be created through [buildEpisode], which drops anything that cannot be played.
 */
@ConsistentCopyVisibility
data class Episode internal constructor(
    val id: EpisodeId,
    override val brandId: BrandId,
    override val title: String,
    val showTitle: String?,
    override val streamUrl: String,
    val duration: Duration,
) : Playable

@Suppress("LongParameterList") // Stands in for the internal constructor: one parameter per field of the model.
fun buildEpisode(
    id: String,
    brandId: String,
    title: String,
    showTitle: String?,
    audioUrl: String?,
    durationSeconds: Int?,
): Episode? {
    val playableUrl = audioUrl?.trim()?.takeIf(::isSecureUrl)
    val displayableTitle = title.trim().takeIf(String::isNotEmpty)
    val duration = durationSeconds?.takeIf { seconds -> seconds > 0 }?.seconds
    if (playableUrl == null || displayableTitle == null || duration == null) return null
    return Episode(
        id = EpisodeId(id),
        brandId = BrandId(brandId),
        title = displayableTitle,
        showTitle = showTitle?.trim()?.takeIf(String::isNotEmpty),
        streamUrl = playableUrl,
        duration = duration,
    )
}
