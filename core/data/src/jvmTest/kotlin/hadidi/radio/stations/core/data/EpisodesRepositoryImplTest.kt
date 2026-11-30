package hadidi.radio.stations.core.data

import hadidi.radio.stations.core.data.mapper.EpisodeMapper
import hadidi.radio.stations.core.domain.model.BrandId
import hadidi.radio.stations.core.network.EpisodesRemoteDataSource
import hadidi.radio.stations.core.network.RemoteEpisode
import hadidi.radio.stations.core.network.RemoteFetchPolicy
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk

class EpisodesRepositoryImplTest :
    FunSpec({

        val remoteDataSource = mockk<EpisodesRemoteDataSource>()

        val episodesRepository = EpisodesRepositoryImpl(
            episodesRemoteDataSource = remoteDataSource,
            episodeMapper = EpisodeMapper(),
        )

        fun remoteEpisode(id: String, audioUrl: String?) = RemoteEpisode(
            id = id,
            title = "Episode $id",
            showTitle = "Show",
            audioUrl = audioUrl,
            durationSeconds = 600,
        )

        test(
            "Given diffusions with and without audio, When getting episodes, Then only playable ones are kept, without duplicates",
        ) {
            coEvery { remoteDataSource.fetchLatestEpisodes(any(), any(), any()) } returns listOf(
                remoteEpisode("A", "https://proxycast.radiofrance.fr/a.mp3"),
                remoteEpisode("B", null),
                remoteEpisode("C", "https://proxycast.radiofrance.fr/a.mp3"),
            )

            val episodes = episodesRepository.getLatestEpisodes(BrandId("FRANCEINTER"), forceRefresh = false)

            episodes.map { episode -> episode.id.value } shouldBe listOf("A")
        }

        FetchScenario.entries.forEach { scenario ->
            test(
                "Given forceRefresh=${scenario.forceRefresh}, When getting episodes, Then it uses ${scenario.policy}",
            ) {
                coEvery { remoteDataSource.fetchLatestEpisodes(any(), any(), any()) } returns emptyList()

                episodesRepository.getLatestEpisodes(BrandId("FRANCECULTURE"), forceRefresh = scenario.forceRefresh)

                coVerify(exactly = 1) {
                    remoteDataSource.fetchLatestEpisodes(
                        stationId = "FRANCECULTURE",
                        count = DIFFUSIONS_PER_REQUEST,
                        fetchPolicy = scenario.policy,
                    )
                }
            }
        }
    })

private enum class FetchScenario(val forceRefresh: Boolean, val policy: RemoteFetchPolicy) {
    CACHED(forceRefresh = false, policy = RemoteFetchPolicy.CACHE_FIRST),
    FORCED(forceRefresh = true, policy = RemoteFetchPolicy.NETWORK_ONLY),
}
