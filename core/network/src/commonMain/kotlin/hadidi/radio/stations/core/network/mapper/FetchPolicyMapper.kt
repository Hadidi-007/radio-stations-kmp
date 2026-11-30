package hadidi.radio.stations.core.network.mapper

import com.apollographql.cache.normalized.FetchPolicy
import hadidi.radio.stations.core.network.RemoteFetchPolicy

/** Keeps Apollo's cache policies out of the module's public API. */
internal class FetchPolicyMapper {

    fun map(fetchPolicy: RemoteFetchPolicy): FetchPolicy = when (fetchPolicy) {
        RemoteFetchPolicy.CACHE_FIRST -> FetchPolicy.CacheFirst
        RemoteFetchPolicy.NETWORK_ONLY -> FetchPolicy.NetworkOnly
    }
}
