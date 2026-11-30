package hadidi.radio.stations.core.network

interface EpisodesRemoteDataSource {

    /** Up to [count] latest diffusions of [stationId], newest first. */
    suspend fun fetchLatestEpisodes(stationId: String, count: Int, fetchPolicy: RemoteFetchPolicy): List<RemoteEpisode>
}
