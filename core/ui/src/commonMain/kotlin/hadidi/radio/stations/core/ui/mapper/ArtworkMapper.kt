package hadidi.radio.stations.core.ui.mapper

import hadidi.radio.stations.core.designsystem.theme.BrandAccent
import hadidi.radio.stations.core.domain.model.KnownBrand
import hadidi.radio.stations.core.domain.model.Playable
import hadidi.radio.stations.core.ui.ArtworkUiModel

/** Public, unlike the data mappers: every feature builds its rows with it. */
class ArtworkMapper {

    fun map(playable: Playable): ArtworkUiModel {
        val accent = when (KnownBrand.of(playable.brandId)) {
            KnownBrand.FRANCE_INTER -> BrandAccent.FRANCE_INTER
            KnownBrand.FRANCEINFO -> BrandAccent.FRANCEINFO
            KnownBrand.FRANCE_MUSIQUE -> BrandAccent.FRANCE_MUSIQUE
            KnownBrand.FRANCE_CULTURE -> BrandAccent.FRANCE_CULTURE
            KnownBrand.MOUV -> BrandAccent.MOUV
            KnownBrand.FIP -> BrandAccent.FIP
            KnownBrand.ICI -> BrandAccent.ICI
            null -> BrandAccent.OTHER
        }
        return ArtworkUiModel(label = accent.labelFor(playable.title), accent = accent)
    }
}
