package hadidi.radio.stations.core.domain.model

sealed interface Playable {
    val brandId: BrandId
    val title: String
    val streamUrl: String
}

/**
 * True when both refer to the same station or episode, whatever metadata the API returned since:
 * a refreshed list must still recognise the item loaded in the player.
 */
fun Playable.isSameItemAs(other: Playable): Boolean = when (this) {
    is Station -> other is Station && other.id == id
    is Episode -> other is Episode && other.id == id
}

internal fun isSecureUrl(url: String): Boolean = url.startsWith(prefix = "https://", ignoreCase = true)
