package hadidi.radio.stations.core.designsystem.theme

/**
 * Visual identity of a Radio France brand. The Open API exposes no logo, so a station or an episode
 * is drawn as a tile in its brand colours with a short lowercase wordmark.
 */
enum class BrandAccent(private val wordmark: String?) {
    FRANCE_INTER("inter"),
    FRANCEINFO("info"),
    FRANCE_MUSIQUE("musique"),
    FRANCE_CULTURE("culture"),
    MOUV("mouv'"),
    FIP("fip"),
    ICI("ici"),
    OTHER(null),
    ;

    /** Text drawn on the tile: the brand wordmark, or the initials of [title] for an unknown brand. */
    fun labelFor(title: String): String = wordmark ?: title.initials()

    fun colors(): BrandColors = when (this) {
        FRANCE_INTER -> BrandPalette.FranceInter
        FRANCEINFO -> BrandPalette.Franceinfo
        FRANCE_MUSIQUE -> BrandPalette.FranceMusique
        FRANCE_CULTURE -> BrandPalette.FranceCulture
        MOUV -> BrandPalette.Mouv
        FIP -> BrandPalette.Fip
        ICI -> BrandPalette.Ici
        OTHER -> BrandPalette.Default
    }
}

private fun String.initials(): String = split(' ', '-', '\'')
    .filter(String::isNotBlank)
    .take(2)
    .joinToString(separator = "") { word -> word.first().uppercase() }
