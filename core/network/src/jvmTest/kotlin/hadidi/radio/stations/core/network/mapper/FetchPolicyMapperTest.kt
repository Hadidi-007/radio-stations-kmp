package hadidi.radio.stations.core.network.mapper

import com.apollographql.cache.normalized.FetchPolicy
import hadidi.radio.stations.core.network.RemoteFetchPolicy
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class FetchPolicyMapperTest :
    FunSpec({

        val fetchPolicyMapper = FetchPolicyMapper()

        test("Given each remote fetch policy, When mapping it, Then the matching Apollo policy is used") {
            fetchPolicyMapper.map(RemoteFetchPolicy.CACHE_FIRST) shouldBe FetchPolicy.CacheFirst
            fetchPolicyMapper.map(RemoteFetchPolicy.NETWORK_ONLY) shouldBe FetchPolicy.NetworkOnly
        }
    })
