package hadidi.radio.stations.core.data.mapper

import hadidi.radio.stations.core.domain.model.StationId
import hadidi.radio.stations.core.domain.model.StationKind
import hadidi.radio.stations.core.network.RemoteBrand
import hadidi.radio.stations.core.network.RemoteStation
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

class BrandMapperTest :
    FunSpec({

        val brandMapper = BrandMapper(stationMapper = StationMapper())

        fun remoteBrand(
            liveStream: String? = "https://icecast.radiofrance.fr/fip-midfi.mp3",
            webRadios: List<RemoteStation> = emptyList(),
            localRadios: List<RemoteStation> = emptyList(),
        ) = RemoteBrand(
            id = "FIP",
            title = "FIP",
            baseline = "La radio la plus éclectique du monde",
            liveStream = liveStream,
            webRadios = webRadios,
            localRadios = localRadios,
        )

        fun remoteStation(id: String, liveStream: String? = "https://icecast.radiofrance.fr/$id.mp3") =
            RemoteStation(id = id, title = "Station $id", description = null, liveStream = liveStream)

        test("Given a brand with a live stream, When mapping, Then the live station uses the brand identity") {
            val brand = brandMapper.map(remoteBrand()).shouldNotBeNull()

            val live = brand.stations.single()
            live.id shouldBe StationId("FIP")
            live.kind shouldBe StationKind.LIVE
            live.title shouldBe "FIP"
            live.description shouldBe "La radio la plus éclectique du monde"
        }

        test("Given web and local radios, When mapping, Then each keeps its kind and unplayable ones are dropped") {
            val brand = brandMapper.map(
                remoteBrand(
                    webRadios = listOf(remoteStation("FIP_ROCK"), remoteStation("FIP_BROKEN", liveStream = null)),
                    localRadios = listOf(remoteStation("FIP_LOCAL")),
                ),
            ).shouldNotBeNull()

            brand.stations.map { station -> station.id.value to station.kind } shouldBe listOf(
                "FIP" to StationKind.LIVE,
                "FIP_ROCK" to StationKind.WEB_RADIO,
                "FIP_LOCAL" to StationKind.LOCAL_RADIO,
            )
        }

        test("Given a brand without live stream but with local radios, When mapping, Then only local radios are kept") {
            val brand = brandMapper.map(
                remoteBrand(liveStream = null, localRadios = listOf(remoteStation("ICI_ALSACE"))),
            ).shouldNotBeNull()

            brand.stations.map { station -> station.kind } shouldBe listOf(StationKind.LOCAL_RADIO)
        }

        test("Given a brand without any playable stream, When mapping, Then the brand is dropped") {
            brandMapper.map(remoteBrand(liveStream = null)).shouldBeNull()
        }
    })
