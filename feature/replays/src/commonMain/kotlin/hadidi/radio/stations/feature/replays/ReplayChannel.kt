package hadidi.radio.stations.feature.replays

import hadidi.radio.stations.core.domain.model.BrandId
import hadidi.radio.stations.core.domain.model.KnownBrand

/**
 * Brands whose diffusions are published as podcast episodes by the Open API. FIP and Mouv' only
 * broadcast music streams: they have no replay to offer.
 */
internal enum class ReplayChannel(brand: KnownBrand, val title: String) {
    FRANCE_INTER(KnownBrand.FRANCE_INTER, "France Inter"),
    FRANCE_CULTURE(KnownBrand.FRANCE_CULTURE, "France Culture"),
    FRANCEINFO(KnownBrand.FRANCEINFO, "franceinfo"),
    FRANCE_MUSIQUE(KnownBrand.FRANCE_MUSIQUE, "France Musique"),
    ;

    val brandId: BrandId = brand.id
}
