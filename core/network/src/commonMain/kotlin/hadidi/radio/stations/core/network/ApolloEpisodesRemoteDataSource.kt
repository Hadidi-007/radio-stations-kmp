package hadidi.radio.stations.core.network

import com.apollographql.apollo.ApolloClient
import com.apollographql.cache.normalized.fetchPolicy
import hadidi.radio.stations.core.network.generated.LatestEpisodesQuery
import hadidi.radio.stations.core.network.generated.type.StationsEnum
import hadidi.radio.stations.core.network.mapper.FetchPolicyMapper
import hadidi.radio.stations.core.network.mapper.RemoteEpisodeMapper

internal class ApolloEpisodesRemoteDataSource(
    private val apolloClient: ApolloClient,
    private val fetchPolicyMapper: FetchPolicyMapper,
    private val remoteEpisodeMapper: RemoteEpisodeMapper,
) : EpisodesRemoteDataSource {

    override suspend fun fetchLatestEpisodes(
        stationId: String,
        count: Int,
        fetchPolicy: RemoteFetchPolicy,
    ): List<RemoteEpisode> {
        val station = StationsEnum.safeValueOf(stationId)
        if (station == StationsEnum.UNKNOWN__) return emptyList()
        return apolloClient.query(
            LatestEpisodesQuery(station = station, count = count),
        )
            .fetchPolicy(fetchPolicyMapper.map(fetchPolicy))
            .execute()
            .rootFieldOrThrow(LatestEpisodesQuery.Data::diffusions)
            ?.edges
            .orEmpty()
            .mapNotNull { edge -> edge?.node }
            .map(remoteEpisodeMapper::map)
    }
}
