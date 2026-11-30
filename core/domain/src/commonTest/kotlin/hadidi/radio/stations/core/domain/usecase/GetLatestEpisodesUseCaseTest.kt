package hadidi.radio.stations.core.domain.usecase

import hadidi.radio.stations.core.domain.model.BrandId
import hadidi.radio.stations.core.testing.FakeEpisodesRepository
import hadidi.radio.stations.core.testing.FakeEpisodesRepository.Request
import hadidi.radio.stations.core.testing.anEpisode
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.result.shouldBeFailure
import io.kotest.matchers.result.shouldBeSuccess
import io.kotest.matchers.shouldBe
import kotlin.coroutines.cancellation.CancellationException

class GetLatestEpisodesUseCaseTest :
    FunSpec({

        isolationMode = IsolationMode.InstancePerRoot

        val episodesRepository = FakeEpisodesRepository()

        val getLatestEpisodesUseCase = GetLatestEpisodesUseCase(episodesRepository = episodesRepository)

        val franceCulture = BrandId("FRANCECULTURE")

        test("Given the API returns episodes, When requested, Then they are returned") {
            episodesRepository.episodesByBrand = mapOf(franceCulture to listOf(anEpisode()))

            getLatestEpisodesUseCase(franceCulture, forceRefresh = true) shouldBeSuccess listOf(anEpisode())
            episodesRepository.requests shouldBe listOf(Request(franceCulture, forceRefresh = true))
        }

        test("Given the API fails, When requested, Then a failure is returned instead of throwing") {
            episodesRepository.failure = IllegalStateException("network")

            getLatestEpisodesUseCase(franceCulture, forceRefresh = false).shouldBeFailure()
        }

        test("Given the caller is cancelled, When requested, Then the cancellation is propagated") {
            episodesRepository.failure = CancellationException("cancelled")

            shouldThrow<CancellationException> { getLatestEpisodesUseCase(franceCulture, forceRefresh = false) }
        }
    })
