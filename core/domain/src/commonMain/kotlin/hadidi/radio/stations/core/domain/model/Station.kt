package hadidi.radio.stations.core.domain.model

/**
 * A live radio stream. Instances can only be created through [buildStation],
 * which guarantees that every station exposes a usable stream.
 */
@ConsistentCopyVisibility
data class Station internal constructor(
    val id: StationId,
    override val brandId: BrandId,
    val kind: StationKind,
    override val title: String,
    val description: String?,
    override val streamUrl: String,
) : Playable

@Suppress("LongParameterList") // Stands in for the internal constructor: one parameter per field of the model.
fun buildStation(
    id: String,
    brandId: String,
    kind: StationKind,
    title: String,
    description: String?,
    streamUrl: String?,
): Station? {
    val playableStreamUrl = streamUrl?.trim()?.takeIf(::isSecureUrl)
    val displayableTitle = title.trim().takeIf(String::isNotEmpty)
    if (playableStreamUrl == null || displayableTitle == null) return null
    return Station(
        id = StationId(id),
        brandId = BrandId(brandId),
        kind = kind,
        title = displayableTitle,
        description = description?.trim()?.takeIf { text ->
            text.isNotEmpty() && !text.isSameWordingAs(
                displayableTitle,
            )
        },
        streamUrl = playableStreamUrl,
    )
}

/** The API sometimes repeats the title as description ("Mouv'" / "Mouv’"): it brings nothing to display. */
private fun String.isSameWordingAs(other: String): Boolean = lettersOnly() == other.lettersOnly()

private fun String.lettersOnly(): String = filter(Char::isLetterOrDigit).lowercase()
