package hadidi.radio.stations.core.network

import com.apollographql.mockserver.assertNoRequest
import hadidi.radio.stations.core.network.mapper.FetchPolicyMapper
import hadidi.radio.stations.core.network.mapper.RemoteEpisodeMapper
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

class ApolloEpisodesRemoteDataSourceTest :
    FunSpec({

        suspend fun TestOpenApi.fetchLatestEpisodes(stationId: String = "FRANCEINTER") = ApolloEpisodesRemoteDataSource(
            apolloClient = apolloClient(),
            fetchPolicyMapper = FetchPolicyMapper(),
            remoteEpisodeMapper = RemoteEpisodeMapper(),
        ).fetchLatestEpisodes(stationId = stationId, count = 30, fetchPolicy = RemoteFetchPolicy.NETWORK_ONLY)

        test("Given diffusions, When fetching the latest episodes, Then each node is mapped and missing ones skipped") {
            withTestOpenApi {
                respond(
                    """{"data":{"diffusions":{"edges":[null,{"node":{"id":"d1","title":"Le journal",""" +
                        """"show":{"title":"Le 13h"},""" +
                        """"podcastEpisode":{"url":"https://d1.mp3","duration":1080}}}]}}}""",
                )

                fetchLatestEpisodes() shouldContainExactly listOf(
                    RemoteEpisode(
                        id = "d1",
                        title = "Le journal",
                        showTitle = "Le 13h",
                        audioUrl = "https://d1.mp3",
                        durationSeconds = 1080,
                    ),
                )
            }
        }

        test("Given null diffusions with a GraphQL error, When fetching, Then it fails with the server message") {
            withTestOpenApi {
                respond("""{"data":{"diffusions":null},"errors":[{"message":"Timeout","path":["diffusions"]}]}""")

                shouldThrow<RemoteGraphQlException> { fetchLatestEpisodes() }.messages shouldBe listOf("Timeout")
            }
        }

        test("Given a station the API does not know, When fetching, Then the list is empty and no request is sent") {
            withTestOpenApi {
                fetchLatestEpisodes(stationId = "NOT_A_STATION").shouldBeEmpty()
                server.assertNoRequest()
            }
        }
    })
