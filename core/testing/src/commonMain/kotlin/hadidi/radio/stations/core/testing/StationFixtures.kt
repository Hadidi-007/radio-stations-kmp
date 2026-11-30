package hadidi.radio.stations.core.testing

import hadidi.radio.stations.core.domain.model.Brand
import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.model.PlaybackStatus
import hadidi.radio.stations.core.domain.model.Station
import hadidi.radio.stations.core.domain.model.StationKind
import hadidi.radio.stations.core.domain.model.buildBrand
import hadidi.radio.stations.core.domain.model.buildStation

fun aStation(
    id: String = "FRANCEINTER",
    brandId: String = "FRANCEINTER",
    kind: StationKind = StationKind.LIVE,
    title: String = "France Inter",
    description: String? = "Le direct de France Inter",
    streamUrl: String = "https://icecast.radiofrance.fr/franceinter-midfi.mp3",
): Station = requireNotNull(
    buildStation(
        id = id,
        brandId = brandId,
        kind = kind,
        title = title,
        description = description,
        streamUrl = streamUrl,
    ),
)

fun aBrand(
    id: String = "FRANCEINTER",
    title: String = "France Inter",
    stations: List<Station> = listOf(aStation(id = id, brandId = id, title = title)),
): Brand = requireNotNull(
    buildBrand(
        id = id,
        title = title,
        stations = stations,
    ),
)

fun franceInter(): Station = aStation()

fun fipRock(): Station = aStation(
    id = "FIP_ROCK",
    brandId = "FIP",
    kind = StationKind.WEB_RADIO,
    title = "FIP Rock",
    description = "Le meilleur du rock",
    streamUrl = "https://icecast.radiofrance.fr/fiprock-midfi.mp3",
)

fun iciAlsace(): Station = aStation(
    id = "FRANCEBLEU_ALSACE",
    brandId = "FRANCEBLEU",
    kind = StationKind.LOCAL_RADIO,
    title = "ICI Alsace",
    description = null,
    streamUrl = "https://icecast.radiofrance.fr/fbalsace-midfi.mp3",
)

fun anActivePlayback(station: Station = franceInter(), status: PlaybackStatus = PlaybackStatus.PLAYING): Playback =
    Playback.Active(playable = station, status = status, progress = null)
