package hadidi.radio.stations.feature.stations

import hadidi.radio.stations.core.domain.model.Brand
import hadidi.radio.stations.core.domain.model.Station

internal sealed interface StationsCatalog {

    data object Loading : StationsCatalog

    data object Failed : StationsCatalog

    data class Loaded(val brands: List<Brand>, val isRefreshing: Boolean) : StationsCatalog
}

internal fun StationsCatalog.loadedOrNull(): StationsCatalog.Loaded? = this as? StationsCatalog.Loaded

internal fun StationsCatalog.Loaded.findStation(stationId: String): Station? =
    brands.firstNotNullOfOrNull { brand -> brand.stations.firstOrNull { station -> station.id.value == stationId } }
