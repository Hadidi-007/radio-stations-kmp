package hadidi.radio.stations.core.data.mapper

import hadidi.radio.stations.core.domain.model.Brand
import hadidi.radio.stations.core.domain.model.StationKind
import hadidi.radio.stations.core.domain.model.buildBrand
import hadidi.radio.stations.core.network.RemoteBrand

internal class BrandMapper(private val stationMapper: StationMapper) {

    fun map(remote: RemoteBrand): Brand? = buildBrand(
        id = remote.id,
        title = remote.title,
        stations = buildList {
            add(stationMapper.map(remote))
            remote.webRadios.mapTo(this) { webRadio ->
                stationMapper.map(webRadio, brandId = remote.id, kind = StationKind.WEB_RADIO)
            }
            remote.localRadios.mapTo(this) { localRadio ->
                stationMapper.map(localRadio, brandId = remote.id, kind = StationKind.LOCAL_RADIO)
            }
        },
    )
}
