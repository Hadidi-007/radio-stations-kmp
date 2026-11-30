package hadidi.radio.stations.core.data

import app.cash.turbine.test
import hadidi.radio.stations.core.data.mapper.AudioMediaMapper
import hadidi.radio.stations.core.data.mapper.PlaybackProgressMapper
import hadidi.radio.stations.core.data.mapper.PlaybackStatusMapper
import hadidi.radio.stations.core.domain.model.Playable
import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.model.PlaybackStatus
import hadidi.radio.stations.core.player.AudioPlayer
import hadidi.radio.stations.core.player.AudioPlayerState
import hadidi.radio.stations.core.player.AudioPlayerStatus
import hadidi.radio.stations.core.player.AudioProgress
import hadidi.radio.stations.core.testing.aPlaybackProgress
import hadidi.radio.stations.core.testing.anEpisode
import hadidi.radio.stations.core.testing.franceInter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class PlayerRepositoryImplTest :
    FunSpec({

        val audioMediaMapper = AudioMediaMapper()

        fun stateOf(playable: Playable, status: AudioPlayerStatus, progress: AudioProgress? = null) =
            AudioPlayerState(mediaId = audioMediaMapper.map(playable).id, status = status, progress = progress)
        lateinit var playerState: MutableStateFlow<AudioPlayerState>
        lateinit var audioPlayer: AudioPlayer
        lateinit var playerRepository: PlayerRepositoryImpl

        beforeTest {
            playerState = MutableStateFlow(AudioPlayerState.Idle)
            audioPlayer = mockk {
                every { state } returns playerState
                justRun { play(any(), any()) }
                justRun { pause() }
                justRun { resume() }
                justRun { seekTo(any()) }
                justRun { stop() }
            }
            playerRepository = PlayerRepositoryImpl(
                audioPlayer = audioPlayer,
                audioMediaMapper = audioMediaMapper,
                playbackStatusMapper = PlaybackStatusMapper(),
                playbackProgressMapper = PlaybackProgressMapper(),
            )
        }

        test("Given nothing loaded, When observing, Then playback is Idle") {
            playerRepository.observePlayback().test {
                awaitItem() shouldBe Playback.Idle
            }
        }

        test("Given a station, When playing it, Then the player receives its media from the start") {
            playerRepository.play(franceInter())

            verify(exactly = 1) {
                audioPlayer.play(audioMediaMapper.map(franceInter()), startPositionMillis = 0)
            }
        }

        test("Given a loaded station, When the player status changes, Then playback follows it") {
            playerRepository.play(franceInter())
            playerState.value = stateOf(franceInter(), AudioPlayerStatus.BUFFERING)

            playerRepository.observePlayback().test {
                awaitItem() shouldBe Playback.Active(
                    playable = franceInter(),
                    status = PlaybackStatus.BUFFERING,
                    progress = null,
                )
                playerState.value = stateOf(franceInter(), AudioPlayerStatus.PLAYING)
                (awaitItem() as Playback.Active).status shouldBe PlaybackStatus.PLAYING
            }
        }

        test("Given a loaded episode, When the player reports a position, Then playback exposes it as progress") {
            playerRepository.play(anEpisode())
            playerState.value = stateOf(
                playable = anEpisode(),
                status = AudioPlayerStatus.PLAYING,
                progress = AudioProgress(positionMillis = 90_000, durationMillis = 1_800_000),
            )

            playerRepository.observePlayback().test {
                awaitItem() shouldBe Playback.Active(
                    playable = anEpisode(),
                    status = PlaybackStatus.PLAYING,
                    progress = aPlaybackProgress(position = 90.seconds, duration = 30.minutes),
                )
            }
        }

        test("Given a loaded station, When the player reports a position, Then it is ignored: a live has no progress") {
            playerRepository.play(franceInter())
            playerState.value = stateOf(
                playable = franceInter(),
                status = AudioPlayerStatus.PLAYING,
                progress = AudioProgress(positionMillis = 90_000, durationMillis = 1_800_000),
            )

            playerRepository.observePlayback().test {
                (awaitItem() as Playback.Active).progress shouldBe null
            }
        }

        test("Given an episode, When playing it from a position, Then the player starts there") {
            playerRepository.play(anEpisode(), startAt = 40.minutes)

            verify(exactly = 1) { audioPlayer.play(any(), startPositionMillis = 2_400_000) }
        }

        test("Given a loaded episode, When resuming and seeking, Then the commands reach the player") {
            playerRepository.play(anEpisode())

            playerRepository.resume()
            playerRepository.seekTo(65.seconds)

            verify(exactly = 1) { audioPlayer.resume() }
            verify(exactly = 1) { audioPlayer.seekTo(65_000) }
        }

        test("Given a playing station, When stopping, Then playback goes back to Idle") {
            playerRepository.play(franceInter())

            playerRepository.stop()

            verify(exactly = 1) { audioPlayer.stop() }
            playerRepository.observePlayback().test {
                awaitItem() shouldBe Playback.Idle
            }
        }

        test("Given episode A at 20 min, When playing B, Then B is loading until the player describes B itself") {
            val episodeA = anEpisode(id = "EPISODE_A")
            val episodeB = anEpisode(id = "EPISODE_B")
            val twentyMinutesOfA = AudioProgress(positionMillis = 1_200_000, durationMillis = 3_000_000)
            playerRepository.play(episodeA)
            playerState.value = stateOf(episodeA, AudioPlayerStatus.PLAYING, twentyMinutesOfA)

            playerRepository.observePlayback().test {
                (awaitItem() as Playback.Active).progress?.position shouldBe 20.minutes

                playerRepository.play(episodeB)
                awaitItem() shouldBe Playback.Active(episodeB, PlaybackStatus.BUFFERING, progress = null)

                // A late update of A (a progress tick) must not be read as the position of B.
                playerState.value = stateOf(
                    episodeA,
                    AudioPlayerStatus.PLAYING,
                    twentyMinutesOfA.copy(positionMillis = 1_200_500),
                )
                awaitItem() shouldBe Playback.Active(episodeB, PlaybackStatus.BUFFERING, progress = null)

                playerState.value = stateOf(
                    episodeB,
                    AudioPlayerStatus.PLAYING,
                    AudioProgress(0, durationMillis = 600_000),
                )
                awaitItem() shouldBe Playback.Active(
                    playable = episodeB,
                    status = PlaybackStatus.PLAYING,
                    progress = aPlaybackProgress(position = 0.seconds, duration = 10.minutes),
                )
            }
        }

        test(
            "Given the state cannot be read once, When observing, Then Idle is emitted and the flow recovers after a pause",
        ) {
            val playbackStatusMapper = mockk<PlaybackStatusMapper> {
                every { map(any()) } throws IllegalStateException("broken state") andThen PlaybackStatus.PLAYING
            }
            val repository = PlayerRepositoryImpl(
                audioPlayer = audioPlayer,
                audioMediaMapper = audioMediaMapper,
                playbackStatusMapper = playbackStatusMapper,
                playbackProgressMapper = PlaybackProgressMapper(),
            )
            repository.play(franceInter())
            playerState.value = stateOf(franceInter(), AudioPlayerStatus.PLAYING)

            runTest {
                repository.observePlayback().test {
                    awaitItem() shouldBe Playback.Idle
                    testScheduler.advanceTimeBy(PLAYBACK_RETRY_DELAY - 1.milliseconds)
                    expectNoEvents()
                    awaitItem() shouldBe Playback.Active(
                        playable = franceInter(),
                        status = PlaybackStatus.PLAYING,
                        progress = null,
                    )
                }
            }
        }
    })
