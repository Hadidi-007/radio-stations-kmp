package hadidi.radio.stations.core.network.mapper

import hadidi.radio.stations.core.network.RemoteBrand
import hadidi.radio.stations.core.network.RemoteStation
import hadidi.radio.stations.core.network.generated.BrandsQuery

internal class RemoteBrandMapper {

    fun map(brand: BrandsQuery.Brand): RemoteBrand = RemoteBrand(
        id = brand.id,
        title = brand.title,
        baseline = brand.baseline,
        liveStream = brand.liveStream,
        webRadios = brand.webRadios.orEmpty().filterNotNull().map(::mapWebRadio),
        localRadios = brand.localRadios.orEmpty().filterNotNull().map(::mapLocalRadio),
    )

    // Apollo generates one type per selection: web and local radios share their fields, not their type.
    private fun mapWebRadio(webRadio: BrandsQuery.WebRadio): RemoteStation = RemoteStation(
        id = webRadio.id,
        title = webRadio.title,
        description = webRadio.description,
        liveStream = webRadio.liveStream,
    )

    private fun mapLocalRadio(localRadio: BrandsQuery.LocalRadio): RemoteStation = RemoteStation(
        id = localRadio.id,
        title = localRadio.title,
        description = localRadio.description,
        liveStream = localRadio.liveStream,
    )
}
