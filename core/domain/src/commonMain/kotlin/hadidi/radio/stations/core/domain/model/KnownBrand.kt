package hadidi.radio.stations.core.domain.model

/** The Radio France brands the app knows by name, with their Open API identifier (written once, here). */
enum class KnownBrand(val id: BrandId) {
    FRANCE_INTER(BrandId("FRANCEINTER")),
    FRANCEINFO(BrandId("FRANCEINFO")),
    FRANCE_MUSIQUE(BrandId("FRANCEMUSIQUE")),
    FRANCE_CULTURE(BrandId("FRANCECULTURE")),
    MOUV(BrandId("MOUV")),
    FIP(BrandId("FIP")),
    ICI(BrandId("FRANCEBLEU")),
    ;

    companion object {
        fun of(id: BrandId): KnownBrand? = entries.firstOrNull { brand -> brand.id == id }
    }
}
