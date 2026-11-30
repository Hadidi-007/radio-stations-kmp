package hadidi.radio.stations.core.network

import com.apollographql.apollo.ApolloClient
import com.apollographql.cache.normalized.fetchPolicy
import hadidi.radio.stations.core.network.generated.BrandsQuery
import hadidi.radio.stations.core.network.mapper.FetchPolicyMapper
import hadidi.radio.stations.core.network.mapper.RemoteBrandMapper

internal class ApolloBrandsRemoteDataSource(
    private val apolloClient: ApolloClient,
    private val fetchPolicyMapper: FetchPolicyMapper,
    private val remoteBrandMapper: RemoteBrandMapper,
) : BrandsRemoteDataSource {

    override suspend fun fetchBrands(fetchPolicy: RemoteFetchPolicy): List<RemoteBrand> =
        apolloClient.query(BrandsQuery())
            .fetchPolicy(fetchPolicyMapper.map(fetchPolicy))
            .execute()
            .rootFieldOrThrow(BrandsQuery.Data::brands)
            .orEmpty()
            .filterNotNull()
            .map(remoteBrandMapper::map)
}
