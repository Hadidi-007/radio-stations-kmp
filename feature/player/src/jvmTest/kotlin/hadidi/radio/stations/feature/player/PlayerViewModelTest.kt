package hadidi.radio.stations.feature.player

import app.cash.turbine.test
import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.usecase.ObservePlaybackUseCase
import hadidi.radio.stations.core.domain.usecase.SeekByUseCase
import hadidi.radio.stations.core.domain.usecase.SeekToUseCase
import hadidi.radio.stations.core.domain.usecase.StopPlaybackUseCase
import hadidi.radio.stations.core.domain.usecase.TogglePlaybackUseCase
import hadidi.radio.stations.core.testing.anActivePlayback
import hadidi.radio.stations.core.testing.anEpisodePlayback
import hadidi.radio.stations.core.ui.mapper.ArtworkMapper
import hadidi.radio.stations.core.ui.mapper.PlaybackVisualMapper
import hadidi.radio.stations.feature.player.model.PlayerUiEvent
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class PlayerViewModelTest :
    FunSpec({

        val observePlaybackUseCase = mockk<ObservePlaybackUseCase>()
        val togglePlaybackUseCase = mockk<TogglePlaybackUseCase>()
        val stopPlaybackUseCase = mockk<StopPlaybackUseCase>()
        val seekByUseCase = mockk<SeekByUseCase>()
        val seekToUseCase = mockk<SeekToUseCase>()

        fun playerViewModel(
            playback: Flow<Playback> = flowOf(
                anEpisodePlayback(duration = 30.minutes),
            ),
        ): PlayerViewModel {
            every { observePlaybackUseCase() } returns playback
            return PlayerViewModel(
                observePlaybackUseCase = observePlaybackUseCase,
                togglePlaybackUseCase = togglePlaybackUseCase,
                stopPlaybackUseCase = stopPlaybackUseCase,
                seekByUseCase = seekByUseCase,
                seekToUseCase = seekToUseCase,
                playerUiStateMapper = PlayerUiStateMapper(ArtworkMapper(), PlaybackVisualMapper()),
            )
        }

        beforeTest {
            clearAllMocks()
            Dispatchers.setMain(UnconfinedTestDispatcher())
            coEvery { togglePlaybackUseCase() } returns Result.success(Unit)
            coEvery { stopPlaybackUseCase() } returns Result.success(Unit)
            coEvery { seekByUseCase(any()) } returns Result.success(Unit)
            coEvery { seekToUseCase(any()) } returns Result.success(Unit)
        }

        afterTest {
            Dispatchers.resetMain()
        }

        test("Given an episode loaded, When observing, Then the player shows it with its progress") {
            playerViewModel().state.test {
                awaitItem().nowPlaying.shouldNotBeNull().progress.shouldNotBeNull()
            }
        }

        test("Given the skip buttons, When pressed, Then the episode moves 5 seconds backward then forward") {
            val viewModel = playerViewModel()

            viewModel.onEvent(PlayerUiEvent.SkipBackward)
            viewModel.onEvent(PlayerUiEvent.SkipForward)

            coVerify(exactly = 1) { seekByUseCase((-5).seconds) }
            coVerify(exactly = 1) { seekByUseCase(5.seconds) }
        }

        test("Given a 30 minutes episode, When the progress bar is released at 40%, Then it seeks to 12 minutes") {
            playerViewModel().onEvent(PlayerUiEvent.SeekTo(fraction = 0.4f))

            coVerify(exactly = 1) { seekToUseCase(12.minutes) }
        }

        test("Given a live station, When the progress bar is released, Then nothing is sought") {
            playerViewModel(playback = flowOf(anActivePlayback())).onEvent(PlayerUiEvent.SeekTo(fraction = 0.4f))

            coVerify(exactly = 0) { seekToUseCase(any()) }
        }

        test("Given nothing loaded, When the progress bar is released, Then nothing is sought") {
            playerViewModel(playback = flowOf(Playback.Idle)).onEvent(PlayerUiEvent.SeekTo(fraction = 0.4f))

            coVerify(exactly = 0) { seekToUseCase(any()) }
        }

        test("Given the player, When play/pause then close are pressed, Then playback is toggled then stopped") {
            val viewModel = playerViewModel()

            viewModel.onEvent(PlayerUiEvent.TogglePlayback)
            viewModel.onEvent(PlayerUiEvent.Close)

            coVerify(exactly = 1) { togglePlaybackUseCase() }
            coVerify(exactly = 1) { stopPlaybackUseCase() }
        }
    })
