package hadidi.radio.stations.core.network

data class RemoteBrand(
    val id: String,
    val title: String,
    val baseline: String?,
    val liveStream: String?,
    val webRadios: List<RemoteStation>,
    val localRadios: List<RemoteStation>,
)

data class RemoteStation(val id: String, val title: String, val description: String?, val liveStream: String?)
