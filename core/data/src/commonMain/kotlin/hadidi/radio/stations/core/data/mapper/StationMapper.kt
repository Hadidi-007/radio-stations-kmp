package hadidi.radio.stations.core.data.mapper

import hadidi.radio.stations.core.domain.model.Station
import hadidi.radio.stations.core.domain.model.StationKind
import hadidi.radio.stations.core.domain.model.buildStation
import hadidi.radio.stations.core.network.RemoteBrand
import hadidi.radio.stations.core.network.RemoteStation

internal class StationMapper {

    /** The main live of a brand has no station of its own in the API: it carries the brand identity. */
    fun map(remote: RemoteBrand): Station? = buildStation(
        id = remote.id,
        brandId = remote.id,
        kind = StationKind.LIVE,
        title = remote.title,
        description = remote.baseline,
        streamUrl = remote.liveStream,
    )

    fun map(remote: RemoteStation, brandId: String, kind: StationKind): Station? = buildStation(
        id = remote.id,
        brandId = brandId,
        kind = kind,
        title = remote.title,
        description = remote.description,
        streamUrl = remote.liveStream,
    )
}
