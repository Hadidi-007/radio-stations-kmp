package hadidi.radio.stations.core.domain.model

/**
 * A Radio France brand (France Inter, FIP, ICI…) and the stations it broadcasts.
 * Instances can only be created through [buildBrand], which guarantees that a brand
 * always holds at least one station, ordered live first, then web radios, then local radios.
 */
@ConsistentCopyVisibility
data class Brand internal constructor(val id: BrandId, val title: String, val stations: List<Station>)

fun Brand.stationsOf(kind: StationKind): List<Station> = stations.filter { station -> station.kind == kind }

fun buildBrand(id: String, title: String, stations: List<Station?>): Brand? {
    val playableStations = stations
        .filterNotNull()
        .distinctBy(Station::id)
        .sortedWith(compareBy<Station> { station -> station.kind.ordinal }.thenBy(Station::title))
        .takeIf(List<Station>::isNotEmpty)
        ?: return null
    return Brand(
        id = BrandId(id),
        title = title.trim(),
        stations = playableStations,
    )
}
