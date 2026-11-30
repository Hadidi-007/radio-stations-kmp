package hadidi.radio.stations.core.network.mapper

import hadidi.radio.stations.core.network.RemoteBrand
import hadidi.radio.stations.core.network.RemoteStation
import hadidi.radio.stations.core.network.generated.BrandsQuery
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class RemoteBrandMapperTest :
    FunSpec({

        val remoteBrandMapper = RemoteBrandMapper()

        fun brand(webRadios: List<BrandsQuery.WebRadio?>?, localRadios: List<BrandsQuery.LocalRadio?>?) =
            BrandsQuery.Brand(
                id = "FIP",
                title = "FIP",
                baseline = "La radio la plus éclectique du monde",
                liveStream = "https://icecast.radiofrance.fr/fip-midfi.mp3",
                webRadios = webRadios,
                localRadios = localRadios,
            )

        test("Given a brand with web and local radios, When mapping it, Then both become remote stations") {
            val webRadio = BrandsQuery.WebRadio(
                id = "FIP_ROCK",
                title = "FIP Rock",
                description = "Le meilleur du rock",
                liveStream = "https://icecast.radiofrance.fr/fiprock-midfi.mp3",
            )
            val localRadio = BrandsQuery.LocalRadio(
                id = "FIP_LOCAL",
                title = "FIP Local",
                description = null,
                liveStream = null,
            )

            remoteBrandMapper.map(brand(webRadios = listOf(webRadio), localRadios = listOf(localRadio))) shouldBe
                RemoteBrand(
                    id = "FIP",
                    title = "FIP",
                    baseline = "La radio la plus éclectique du monde",
                    liveStream = "https://icecast.radiofrance.fr/fip-midfi.mp3",
                    webRadios = listOf(
                        RemoteStation(
                            id = "FIP_ROCK",
                            title = "FIP Rock",
                            description = "Le meilleur du rock",
                            liveStream = "https://icecast.radiofrance.fr/fiprock-midfi.mp3",
                        ),
                    ),
                    localRadios = listOf(
                        RemoteStation(id = "FIP_LOCAL", title = "FIP Local", description = null, liveStream = null),
                    ),
                )
        }

        test("Given missing or null radios, When mapping the brand, Then its radio lists are empty") {
            val remoteBrand = remoteBrandMapper.map(brand(webRadios = null, localRadios = listOf(null)))

            remoteBrand.webRadios shouldBe emptyList()
            remoteBrand.localRadios shouldBe emptyList()
        }
    })
