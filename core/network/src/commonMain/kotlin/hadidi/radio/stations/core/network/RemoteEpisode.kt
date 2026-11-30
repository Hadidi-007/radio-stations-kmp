package hadidi.radio.stations.core.network

data class RemoteEpisode(
    val id: String,
    val title: String,
    val showTitle: String?,
    val audioUrl: String?,
    val durationSeconds: Int?,
)
