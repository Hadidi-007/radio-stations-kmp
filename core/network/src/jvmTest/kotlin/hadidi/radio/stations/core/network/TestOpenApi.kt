package hadidi.radio.stations.core.network

import com.apollographql.apollo.ApolloClient
import com.apollographql.mockserver.MockServer
import com.apollographql.mockserver.enqueueString
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * A local GraphQL server and the real client pointed at it, with a clock the test moves: the data
 * sources are tested through the same cache, headers and parsing as in the app.
 */
internal class TestOpenApi(val server: MockServer) {

    private val clock = TestClock()
    private var client: ApolloClient? = null

    suspend fun apolloClient(): ApolloClient = client ?: createApolloClient(
        config = OpenApiConfig(endpoint = server.url(), apiKey = TEST_API_KEY),
        clock = clock,
    ).also { client = it }

    fun advanceBy(duration: Duration) {
        clock.now += duration
    }

    fun respond(json: String) {
        server.enqueueString(json)
    }

    fun close() {
        client?.close()
        server.close()
    }
}

internal suspend fun withTestOpenApi(block: suspend TestOpenApi.() -> Unit) {
    val openApi = TestOpenApi(MockServer())
    try {
        openApi.block()
    } finally {
        openApi.close()
    }
}

internal const val TEST_API_KEY = "test-key"

private class TestClock : Clock {
    var now: Instant = Instant.parse("2026-11-29T08:00:00Z")

    override fun now(): Instant = now
}
