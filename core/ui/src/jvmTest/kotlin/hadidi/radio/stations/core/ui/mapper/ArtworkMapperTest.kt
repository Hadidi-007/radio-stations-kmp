package hadidi.radio.stations.core.ui.mapper

import hadidi.radio.stations.core.designsystem.theme.BrandAccent
import hadidi.radio.stations.core.domain.model.KnownBrand
import hadidi.radio.stations.core.testing.aStation
import hadidi.radio.stations.core.testing.franceInter
import hadidi.radio.stations.core.ui.ArtworkUiModel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class ArtworkMapperTest :
    FunSpec({

        val artworkMapper = ArtworkMapper()

        test("Given a known brand, When building the artwork, Then it shows the brand wordmark") {
            artworkMapper.map(franceInter()) shouldBe ArtworkUiModel(label = "inter", accent = BrandAccent.FRANCE_INTER)
        }

        test(
            "Given ICI, whose Open API identifier is FRANCEBLEU, When building the artwork, Then it has the ICI identity",
        ) {
            artworkMapper.map(aStation(brandId = "FRANCEBLEU", title = "ICI Alsace")).accent shouldBe BrandAccent.ICI
        }

        KnownBrand.entries.forEach { brand ->
            test("Given $brand, When building its artwork, Then it has its own identity") {
                artworkMapper.map(aStation(brandId = brand.id.value)).accent shouldNotBe BrandAccent.OTHER
            }
        }

        test("Given an unknown brand, When building the artwork, Then it shows the title initials") {
            artworkMapper.map(aStation(id = "NEW", brandId = "NEW", title = "Nouvelle Radio")) shouldBe
                ArtworkUiModel(label = "NR", accent = BrandAccent.OTHER)
        }
    })
