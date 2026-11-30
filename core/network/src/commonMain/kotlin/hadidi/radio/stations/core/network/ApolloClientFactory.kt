package hadidi.radio.stations.core.network

import com.apollographql.apollo.ApolloClient
import com.apollographql.cache.normalized.api.CacheControlCacheResolver
import com.apollographql.cache.normalized.api.DefaultCacheKeyGenerator
import com.apollographql.cache.normalized.api.DefaultCacheResolver
import com.apollographql.cache.normalized.api.GlobalMaxAgeProvider
import com.apollographql.cache.normalized.clock
import com.apollographql.cache.normalized.memory.MemoryCacheFactory
import com.apollographql.cache.normalized.normalizedCache
import com.apollographql.cache.normalized.storeReceivedDate
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours

/**
 * The Open API key is limited to 1000 requests a day: a normalized cache serves every non forced
 * read for an hour, so only an explicit refresh or an expired entry hits the network again.
 *
 * Expiration is client controlled: the cache stores the date each field was received, and
 * [CacheControlCacheResolver] treats a field older than [CACHE_MAX_AGE] as a cache miss, which
 * sends a cache first read back to the network. [clock] exists for tests.
 */
internal fun createApolloClient(config: OpenApiConfig, clock: Clock = Clock.System): ApolloClient {
    val maxAgeProvider = GlobalMaxAgeProvider(CACHE_MAX_AGE)
    return ApolloClient.Builder()
        .serverUrl(config.endpoint)
        .addHttpHeader(name = API_KEY_HEADER, value = config.apiKey)
        .normalizedCache(
            normalizedCacheFactory = MemoryCacheFactory(maxSizeBytes = MEMORY_CACHE_SIZE_BYTES),
            cacheKeyGenerator = DefaultCacheKeyGenerator,
            cacheResolver = CacheControlCacheResolver(
                maxAgeProvider = maxAgeProvider,
                delegateResolver = DefaultCacheResolver,
            ),
            maxAgeProvider = maxAgeProvider,
        )
        .storeReceivedDate(true)
        .clock { clock.now().toEpochMilliseconds() }
        .build()
}

internal const val API_KEY_HEADER = "X-Token"
internal val CACHE_MAX_AGE = 1.hours
private const val MEMORY_CACHE_SIZE_BYTES = 2 * 1024 * 1024
