package hadidi.radio.stations.core.data.mapper

import hadidi.radio.stations.core.domain.model.StationKind
import hadidi.radio.stations.core.network.RemoteStation
import hadidi.radio.stations.core.testing.fipRock
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

class StationMapperTest :
    FunSpec({

        val stationMapper = StationMapper()

        val remoteStation = RemoteStation(
            id = "FIP_ROCK",
            title = "FIP Rock",
            description = "Le meilleur du rock",
            liveStream = "https://icecast.radiofrance.fr/fiprock-midfi.mp3",
        )

        test("Given a web radio, When mapping it, Then it belongs to its brand with the given kind") {
            stationMapper.map(remoteStation, brandId = "FIP", kind = StationKind.WEB_RADIO) shouldBe fipRock()
        }

        test("Given a station without stream, When mapping it, Then it is dropped") {
            stationMapper.map(remoteStation.copy(liveStream = null), brandId = "FIP", kind = StationKind.WEB_RADIO)
                .shouldBeNull()
        }
    })
