package hadidi.radio.stations.core.domain.model

import hadidi.radio.stations.core.testing.aStation
import hadidi.radio.stations.core.testing.fipRock
import hadidi.radio.stations.core.testing.iciAlsace
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

class BrandTest :
    FunSpec({

        test(
            "Given stations of every kind, When building a brand, Then live comes first, then web radios, then local radios by title",
        ) {
            val live = aStation()
            val webRadio = fipRock()
            val localZ = iciAlsace().copy(id = StationId("Z"), title = "ICI Zone")
            val localA = iciAlsace()

            val brand = buildBrand(
                id = "BRAND",
                title = "Brand",
                stations = listOf(localZ, webRadio, null, localA, live),
            ).shouldNotBeNull()

            brand.stations shouldBe listOf(live, webRadio, localA, localZ)
        }

        test("Given duplicated stations, When building a brand, Then each station is kept once") {
            val brand = buildBrand(
                id = "BRAND",
                title = "Brand",
                stations = listOf(aStation(), aStation()),
            ).shouldNotBeNull()

            brand.stations shouldBe listOf(aStation())
        }

        test("Given no playable station, When building a brand, Then no brand is built") {
            buildBrand(id = "FRANCEBLEU", title = "ICI", stations = listOf(null)).shouldBeNull()
        }

        test("Given a brand, When asking stations of a kind, Then only this kind is returned") {
            val brand = buildBrand(
                id = "FIP",
                title = "FIP",
                stations = listOf(aStation(), fipRock()),
            ).shouldNotBeNull()

            brand.stationsOf(StationKind.WEB_RADIO) shouldBe listOf(fipRock())
        }
    })
