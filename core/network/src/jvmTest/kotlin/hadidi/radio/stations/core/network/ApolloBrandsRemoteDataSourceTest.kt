package hadidi.radio.stations.core.network

import com.apollographql.apollo.exception.ApolloHttpException
import com.apollographql.mockserver.enqueueError
import hadidi.radio.stations.core.network.mapper.FetchPolicyMapper
import hadidi.radio.stations.core.network.mapper.RemoteBrandMapper
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

class ApolloBrandsRemoteDataSourceTest :
    FunSpec({

        suspend fun TestOpenApi.fetchBrands(fetchPolicy: RemoteFetchPolicy = RemoteFetchPolicy.NETWORK_ONLY) =
            ApolloBrandsRemoteDataSource(
                apolloClient = apolloClient(),
                fetchPolicyMapper = FetchPolicyMapper(),
                remoteBrandMapper = RemoteBrandMapper(),
            ).fetchBrands(fetchPolicy)

        test("Given a brand with its web and local radios, When fetching brands, Then they are mapped") {
            withTestOpenApi {
                respond(
                    """{"data":{"brands":[{"id":"FIP","title":"FIP","baseline":"Éclectique",""" +
                        """"liveStream":"https://fip.mp3",""" +
                        """"webRadios":[{"id":"FIP_ROCK","title":"FIP Rock","description":null,"liveStream":"https://rock.mp3"}],""" +
                        """"localRadios":[]}]}}""",
                )

                fetchBrands() shouldContainExactly listOf(
                    RemoteBrand(
                        id = "FIP",
                        title = "FIP",
                        baseline = "Éclectique",
                        liveStream = "https://fip.mp3",
                        webRadios = listOf(
                            RemoteStation(
                                id = "FIP_ROCK",
                                title = "FIP Rock",
                                description = null,
                                liveStream = "https://rock.mp3",
                            ),
                        ),
                        localRadios = emptyList(),
                    ),
                )
            }
        }

        test("Given null brands with a GraphQL error, When fetching brands, Then it fails with the server message") {
            withTestOpenApi {
                respond("""{"data":{"brands":null},"errors":[{"message":"Brands unavailable","path":["brands"]}]}""")

                shouldThrow<RemoteGraphQlException> { fetchBrands() }.messages shouldBe listOf("Brands unavailable")
            }
        }

        test("Given a GraphQL error without any data, When fetching brands, Then it fails with the server message") {
            withTestOpenApi {
                respond("""{"data":null,"errors":[{"message":"Invalid token"}]}""")

                shouldThrow<RemoteGraphQlException> { fetchBrands() }.messages shouldBe listOf("Invalid token")
            }
        }

        test("Given a GraphQL error on one brand only, When fetching brands, Then the other brands are kept") {
            withTestOpenApi {
                respond(
                    """{"data":{"brands":[null,{"id":"FIP","title":"FIP","baseline":null,"liveStream":null,""" +
                        """"webRadios":[],"localRadios":[]}]},"errors":[{"message":"Brand failed","path":["brands",0]}]}""",
                )

                fetchBrands().map(RemoteBrand::id) shouldBe listOf("FIP")
            }
        }

        test("Given an HTTP error, When fetching brands, Then it fails with the transport error") {
            withTestOpenApi {
                server.enqueueError(statusCode = 503)

                shouldThrow<ApolloHttpException> { fetchBrands() }.statusCode shouldBe 503
            }
        }

        test("Given a GraphQL error kept in the cache, When retrying cache first, Then the network is asked again") {
            withTestOpenApi {
                respond("""{"data":{"brands":null},"errors":[{"message":"Brands unavailable","path":["brands"]}]}""")
                shouldThrow<RemoteGraphQlException> { fetchBrands(RemoteFetchPolicy.CACHE_FIRST) }
                respond(
                    """{"data":{"brands":[{"id":"FIP","title":"FIP","baseline":null,"liveStream":null,""" +
                        """"webRadios":[],"localRadios":[]}]}}""",
                )

                fetchBrands(RemoteFetchPolicy.CACHE_FIRST).map(RemoteBrand::id) shouldBe listOf("FIP")
            }
        }
    })
