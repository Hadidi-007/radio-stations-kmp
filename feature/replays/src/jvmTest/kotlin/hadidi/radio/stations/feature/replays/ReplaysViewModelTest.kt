package hadidi.radio.stations.feature.replays

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import hadidi.radio.stations.core.designsystem.components.PlaybackVisual
import hadidi.radio.stations.core.domain.model.BrandId
import hadidi.radio.stations.core.domain.model.Episode
import hadidi.radio.stations.core.domain.model.EpisodeId
import hadidi.radio.stations.core.domain.usecase.GetLatestEpisodesUseCase
import hadidi.radio.stations.core.domain.usecase.ObservePlaybackUseCase
import hadidi.radio.stations.core.domain.usecase.ObserveResumePointsUseCase
import hadidi.radio.stations.core.domain.usecase.PlayOrPauseUseCase
import hadidi.radio.stations.core.testing.aResumePoint
import hadidi.radio.stations.core.testing.anEpisode
import hadidi.radio.stations.core.testing.anEpisodePlayback
import hadidi.radio.stations.core.ui.mapper.ArtworkMapper
import hadidi.radio.stations.core.ui.mapper.PlaybackVisualMapper
import hadidi.radio.stations.feature.replays.model.EpisodeListUiState
import hadidi.radio.stations.feature.replays.model.ReplaysUiEvent
import hadidi.radio.stations.feature.replays.model.ResumeUiModel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.time.Duration.Companion.minutes

@OptIn(ExperimentalCoroutinesApi::class)
class ReplaysViewModelTest :
    FunSpec({

        val getLatestEpisodesUseCase = mockk<GetLatestEpisodesUseCase>()
        val playOrPauseUseCase = mockk<PlayOrPauseUseCase>()
        val observePlaybackUseCase = mockk<ObservePlaybackUseCase>()
        val observeResumePointsUseCase = mockk<ObserveResumePointsUseCase>()

        val franceInter = BrandId("FRANCEINTER")
        val franceCulture = BrandId("FRANCECULTURE")
        val cultureEpisode = anEpisode(brandId = "FRANCECULTURE")

        fun replaysViewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()) = ReplaysViewModel(
            getLatestEpisodesUseCase = getLatestEpisodesUseCase,
            playOrPauseUseCase = playOrPauseUseCase,
            observePlaybackUseCase = observePlaybackUseCase,
            observeResumePointsUseCase = observeResumePointsUseCase,
            replaysUiStateMapper = ReplaysUiStateMapper(ArtworkMapper(), PlaybackVisualMapper()),
            savedStateHandle = savedStateHandle,
        )

        beforeTest {
            clearAllMocks()
            Dispatchers.setMain(UnconfinedTestDispatcher())
            every { observePlaybackUseCase() } returns flowOf(anEpisodePlayback(episode = cultureEpisode))
            every { observeResumePointsUseCase() } returns flowOf(emptyMap())
            coEvery { playOrPauseUseCase(any()) } returns Result.success(Unit)
            coEvery { getLatestEpisodesUseCase(franceInter, any()) } returns Result.success(emptyList())
            coEvery { getLatestEpisodesUseCase(franceCulture, any()) } returns Result.success(listOf(cultureEpisode))
        }

        afterTest {
            Dispatchers.resetMain()
        }

        test(
            "Given the first channel has no replay, When the screen opens, Then it is selected and the empty state shown",
        ) {
            replaysViewModel().state.test {
                val state = awaitItem()
                state.channels.first { channel -> channel.isSelected }.brandId shouldBe "FRANCEINTER"
                state.episodes shouldBe EpisodeListUiState.Empty
            }
        }

        test(
            "Given another channel, When it is selected, Then its episodes are shown with the one on air highlighted",
        ) {
            val viewModel = replaysViewModel()
            viewModel.state.test {
                awaitItem()
                viewModel.onEvent(ReplaysUiEvent.ChannelSelected("FRANCECULTURE"))
                val episodes = expectMostRecentItem().episodes.shouldBeInstanceOf<EpisodeListUiState.Content>().episodes
                episodes.single().playback shouldBe PlaybackVisual.PLAYING
            }
        }

        test(
            "Given a slow channel, When another channel is selected before it answers, Then the late answer is ignored",
        ) {
            val slowAnswer = CompletableDeferred<Result<List<Episode>>>()
            coEvery { getLatestEpisodesUseCase(franceInter, any()) } coAnswers { slowAnswer.await() }
            val viewModel = replaysViewModel()

            viewModel.onEvent(ReplaysUiEvent.ChannelSelected("FRANCECULTURE"))
            slowAnswer.complete(Result.success(emptyList()))

            viewModel.state.test {
                expectMostRecentItem().episodes.shouldBeInstanceOf<EpisodeListUiState.Content>()
            }
        }

        test("Given the request fails, When retrying, Then the episodes are shown") {
            coEvery { getLatestEpisodesUseCase(franceInter, any()) } returnsMany listOf(
                Result.failure(IllegalStateException("network")),
                Result.success(listOf(anEpisode(brandId = "FRANCEINTER"))),
            )
            val viewModel = replaysViewModel()
            viewModel.state.test {
                awaitItem().episodes shouldBe EpisodeListUiState.Error
                viewModel.onEvent(ReplaysUiEvent.Retry)
                expectMostRecentItem().episodes.shouldBeInstanceOf<EpisodeListUiState.Content>()
            }
        }

        test("Given episodes are shown, When refreshing, Then the latest episodes are fetched and the spinner stops") {
            val viewModel = replaysViewModel()
            viewModel.onEvent(ReplaysUiEvent.ChannelSelected("FRANCECULTURE"))

            viewModel.onEvent(ReplaysUiEvent.Refresh)

            coVerify(exactly = 1) { getLatestEpisodesUseCase(franceCulture, forceRefresh = true) }
            viewModel.state.test {
                expectMostRecentItem().episodes.shouldBeInstanceOf<EpisodeListUiState.Content>().isRefreshing shouldBe
                    false
            }
        }

        test("Given episodes are shown, When the refresh fails, Then the episodes are kept") {
            coEvery {
                getLatestEpisodesUseCase(
                    franceCulture,
                    forceRefresh = true,
                )
            } returns Result.failure(IllegalStateException("network"))
            val viewModel = replaysViewModel()
            viewModel.onEvent(ReplaysUiEvent.ChannelSelected("FRANCECULTURE"))

            viewModel.onEvent(ReplaysUiEvent.Refresh)

            viewModel.state.test {
                val content = expectMostRecentItem().episodes.shouldBeInstanceOf<EpisodeListUiState.Content>()
                content.episodes.single().id shouldBe cultureEpisode.id.value
                content.isRefreshing shouldBe false
            }
        }

        test("Given an empty channel, When refreshing, Then the API is asked again") {
            val viewModel = replaysViewModel()

            viewModel.onEvent(ReplaysUiEvent.Refresh)

            coVerify(exactly = 1) { getLatestEpisodesUseCase(franceInter, forceRefresh = true) }
        }

        test("Given episodes are shown, When one is clicked, Then it is played") {
            val viewModel = replaysViewModel()
            viewModel.onEvent(ReplaysUiEvent.ChannelSelected("FRANCECULTURE"))

            viewModel.onEvent(ReplaysUiEvent.EpisodeClicked(cultureEpisode.id.value))

            coVerify(exactly = 1) { playOrPauseUseCase(cultureEpisode) }
        }
        test(
            "Given a replay left at 12 of 30 min, When the list is shown, Then the row shows 18 min left and its progress",
        ) {
            val point = aResumePoint(episodeId = cultureEpisode.id.value, position = 12.minutes, duration = 30.minutes)
            every { observeResumePointsUseCase() } returns flowOf(mapOf(EpisodeId(cultureEpisode.id.value) to point))
            val viewModel = replaysViewModel()

            viewModel.state.test {
                awaitItem()
                viewModel.onEvent(ReplaysUiEvent.ChannelSelected("FRANCECULTURE"))
                val episode = expectMostRecentItem().episodes.shouldBeInstanceOf<EpisodeListUiState.Content>().episodes.single()
                episode.resume shouldBe ResumeUiModel(listenedFraction = 0.4f, remainingMinutes = 18)
            }
        }

        test(
            "Given a channel saved before the process died, When the screen is created again, Then that channel is loaded",
        ) {
            replaysViewModel(savedStateHandle = SavedStateHandle(mapOf("selectedChannel" to "FRANCE_CULTURE")))

            coVerify(exactly = 1) { getLatestEpisodesUseCase(franceCulture, false) }
            coVerify(exactly = 0) { getLatestEpisodesUseCase(franceInter, any()) }
        }
    })
