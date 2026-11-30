package hadidi.radio.stations.core.network

import com.apollographql.mockserver.assertNoRequest
import com.apollographql.mockserver.awaitRequest
import hadidi.radio.stations.core.network.mapper.FetchPolicyMapper
import hadidi.radio.stations.core.network.mapper.RemoteBrandMapper
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.seconds

class ApolloClientFactoryTest :
    FunSpec({

        fun TestOpenApi.respondBrandTitled(title: String) {
            respond(
                """{"data":{"brands":[{"id":"FIP","title":"$title","baseline":null,""" +
                    """"liveStream":null,"webRadios":[],"localRadios":[]}]}}""",
            )
        }

        suspend fun TestOpenApi.fetchTitles(fetchPolicy: RemoteFetchPolicy): List<String> =
            ApolloBrandsRemoteDataSource(
                apolloClient = apolloClient(),
                fetchPolicyMapper = FetchPolicyMapper(),
                remoteBrandMapper = RemoteBrandMapper(),
            ).fetchBrands(fetchPolicy).map(RemoteBrand::title)

        test("Given a cache read younger than the max age, When reading cache first, Then the network is not called") {
            withTestOpenApi {
                respondBrandTitled("FIP")
                fetchTitles(RemoteFetchPolicy.CACHE_FIRST) shouldBe listOf("FIP")
                server.awaitRequest()

                advanceBy(CACHE_MAX_AGE - 1.seconds)

                fetchTitles(RemoteFetchPolicy.CACHE_FIRST) shouldBe listOf("FIP")
                server.assertNoRequest()
            }
        }

        test("Given a cache read as old as the max age, When reading cache first, Then it is fetched again") {
            withTestOpenApi {
                respondBrandTitled("FIP")
                fetchTitles(RemoteFetchPolicy.CACHE_FIRST)

                advanceBy(CACHE_MAX_AGE)
                respondBrandTitled("FIP updated")

                fetchTitles(RemoteFetchPolicy.CACHE_FIRST) shouldBe listOf("FIP updated")
            }
        }

        test("Given a fresh cache, When forcing the network, Then the network answer replaces it") {
            withTestOpenApi {
                respondBrandTitled("FIP")
                fetchTitles(RemoteFetchPolicy.CACHE_FIRST)
                respondBrandTitled("FIP updated")

                fetchTitles(RemoteFetchPolicy.NETWORK_ONLY) shouldBe listOf("FIP updated")
                fetchTitles(RemoteFetchPolicy.CACHE_FIRST) shouldBe listOf("FIP updated")
            }
        }

        test("Given any request, When it reaches the server, Then it carries the API key") {
            withTestOpenApi {
                respondBrandTitled("FIP")
                fetchTitles(RemoteFetchPolicy.NETWORK_ONLY)

                val apiKey = server.awaitRequest().headers
                    .filterKeys { name -> name.equals(API_KEY_HEADER, ignoreCase = true) }
                    .values
                    .single()
                apiKey shouldBe TEST_API_KEY
            }
        }
    })
