package hadidi.radio.stations.feature.stations

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import hadidi.radio.stations.core.domain.model.Brand
import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.model.StationKind
import hadidi.radio.stations.core.domain.usecase.GetBrandsUseCase
import hadidi.radio.stations.core.domain.usecase.ObservePlaybackUseCase
import hadidi.radio.stations.core.domain.usecase.PlayOrPauseUseCase
import hadidi.radio.stations.core.testing.aBrand
import hadidi.radio.stations.core.testing.aStation
import hadidi.radio.stations.core.testing.franceInter
import hadidi.radio.stations.core.ui.mapper.ArtworkMapper
import hadidi.radio.stations.core.ui.mapper.PlaybackVisualMapper
import hadidi.radio.stations.feature.stations.model.StationListUiState
import hadidi.radio.stations.feature.stations.model.StationSectionUiModel
import hadidi.radio.stations.feature.stations.model.StationsUiEvent
import hadidi.radio.stations.feature.stations.model.StationsUiState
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

@OptIn(ExperimentalCoroutinesApi::class)
class StationsViewModelTest :
    FunSpec({

        val getBrandsUseCase = mockk<GetBrandsUseCase>()
        val observePlaybackUseCase = mockk<ObservePlaybackUseCase>()
        val playOrPauseUseCase = mockk<PlayOrPauseUseCase>()

        val brands: List<Brand> = listOf(aBrand())

        fun stationsViewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()) = StationsViewModel(
            getBrandsUseCase = getBrandsUseCase,
            playOrPauseUseCase = playOrPauseUseCase,
            observePlaybackUseCase = observePlaybackUseCase,
            stationsUiStateMapper = StationsUiStateMapper(ArtworkMapper(), PlaybackVisualMapper()),
            savedStateHandle = savedStateHandle,
        )

        beforeTest {
            clearAllMocks()
            Dispatchers.setMain(UnconfinedTestDispatcher())
            every { observePlaybackUseCase() } returns flowOf(Playback.Idle)
            coEvery { playOrPauseUseCase(any()) } returns Result.success(Unit)
        }

        afterTest {
            Dispatchers.resetMain()
        }

        test("Given brands are loading, When observing, Then state is Loading then Content") {
            val response = CompletableDeferred<Result<List<Brand>>>()
            coEvery { getBrandsUseCase(forceRefresh = false) } coAnswers { response.await() }
            stationsViewModel().state.test {
                awaitItem().list shouldBe StationListUiState.Loading
                response.complete(Result.success(brands))
                awaitItem().list.shouldBeInstanceOf<StationListUiState.Content>()
            }
        }

        test("Given loading fails, When retrying, Then the content is displayed") {
            coEvery { getBrandsUseCase(forceRefresh = false) } returnsMany listOf(
                Result.failure(IllegalStateException("network")),
                Result.success(brands),
            )
            val viewModel = stationsViewModel()
            viewModel.state.test {
                awaitItem().list shouldBe StationListUiState.Error
                viewModel.onEvent(StationsUiEvent.Retry)
                awaitItem().list shouldBe StationListUiState.Loading
                awaitItem().list.shouldBeInstanceOf<StationListUiState.Content>()
            }
        }

        test("Given content is displayed, When refresh fails, Then the content is kept") {
            coEvery { getBrandsUseCase(forceRefresh = false) } returns Result.success(brands)
            coEvery { getBrandsUseCase(forceRefresh = true) } returns Result.failure(IllegalStateException("network"))
            val viewModel = stationsViewModel()
            viewModel.state.test {
                val content = awaitItem().list.shouldBeInstanceOf<StationListUiState.Content>()
                viewModel.onEvent(StationsUiEvent.Refresh)
                expectMostRecentItem().list shouldBe content
            }
            coVerify(exactly = 1) { getBrandsUseCase(forceRefresh = true) }
        }

        test("Given content is displayed, When a station is clicked, Then it is played") {
            coEvery { getBrandsUseCase(forceRefresh = false) } returns Result.success(brands)
            val viewModel = stationsViewModel()
            viewModel.onEvent(StationsUiEvent.StationClicked(stationId = "FRANCEINTER"))
            coVerify(exactly = 1) { playOrPauseUseCase(franceInter()) }
        }

        test(
            "Given content is displayed, When a section is expanded then collapsed, Then its full list is shown then hidden",
        ) {
            val brand = aBrand(
                id = "FIP",
                title = "FIP",
                stations = (1..8).map { index ->
                    aStation(id = "FIP_$index", brandId = "FIP", kind = StationKind.WEB_RADIO, title = "FIP $index")
                },
            )
            coEvery { getBrandsUseCase(forceRefresh = false) } returns Result.success(listOf(brand))
            val viewModel = stationsViewModel()
            viewModel.state.test {
                awaitItem().webRadiosOfFip().stations.size shouldBe COLLAPSED_STATION_COUNT
                viewModel.onEvent(StationsUiEvent.SectionExpansionToggled("web-radios-FIP"))
                awaitItem().webRadiosOfFip().stations.size shouldBe 8
                viewModel.onEvent(StationsUiEvent.SectionExpansionToggled("web-radios-FIP"))
                awaitItem().webRadiosOfFip().stations.size shouldBe COLLAPSED_STATION_COUNT
            }
        }

        test("Given content is displayed, When an unknown station is clicked, Then nothing is played") {
            coEvery { getBrandsUseCase(forceRefresh = false) } returns Result.success(brands)
            val viewModel = stationsViewModel()
            viewModel.onEvent(StationsUiEvent.StationClicked(stationId = "UNKNOWN"))
            coVerify(exactly = 0) { playOrPauseUseCase(any()) }
        }
    })

private fun StationsUiState.webRadiosOfFip(): StationSectionUiModel =
    (list as StationListUiState.Content).sections.single { section -> section.id == "web-radios-FIP" }
