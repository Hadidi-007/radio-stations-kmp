package hadidi.radio.stations.feature.player

import hadidi.radio.stations.core.designsystem.components.PlaybackVisual
import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.model.PlaybackStatus
import hadidi.radio.stations.core.testing.anActivePlayback
import hadidi.radio.stations.core.testing.anEpisodePlayback
import hadidi.radio.stations.core.ui.mapper.ArtworkMapper
import hadidi.radio.stations.core.ui.mapper.PlaybackVisualMapper
import hadidi.radio.stations.feature.player.model.ProgressUiModel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class PlayerUiStateMapperTest :
    FunSpec({

        val playerUiStateMapper = PlayerUiStateMapper(ArtworkMapper(), PlaybackVisualMapper())

        test("Given nothing loaded, When building the player, Then it is hidden") {
            playerUiStateMapper.map(Playback.Idle).nowPlaying.shouldBeNull()
        }

        test("Given a live station, When building the player, Then it shows the station without progress") {
            val nowPlaying = playerUiStateMapper.map(
                anActivePlayback(status = PlaybackStatus.BUFFERING),
            ).nowPlaying.shouldNotBeNull()

            nowPlaying.title shouldBe "France Inter"
            nowPlaying.subtitle shouldBe "Le direct de France Inter"
            nowPlaying.playback shouldBe PlaybackVisual.BUFFERING
            nowPlaying.isOnAir shouldBe true
            nowPlaying.progress.shouldBeNull()
        }

        test(
            "Given a paused episode at 7m30 of 30m, When building the player, Then it shows its show, position and remaining time",
        ) {
            val nowPlaying = playerUiStateMapper.map(
                anEpisodePlayback(status = PlaybackStatus.PAUSED, position = 450.seconds, duration = 30.minutes),
            ).nowPlaying.shouldNotBeNull()

            nowPlaying.subtitle shouldBe "Carnets de santé"
            nowPlaying.isOnAir shouldBe false
            nowPlaying.progress shouldBe ProgressUiModel(
                fraction = 0.25f,
                elapsedLabel = "7:30",
                remainingLabel = "22:30",
                remainingMinutes = 23,
            )
        }

        ClockScenario.entries.forEach { scenario ->
            test("Given ${scenario.duration}, When formatting it, Then it reads ${scenario.expected}") {
                scenario.duration.toClockLabel() shouldBe scenario.expected
            }
        }
    })

private enum class ClockScenario(val duration: Duration, val expected: String) {
    ZERO(duration = Duration.ZERO, expected = "0:00"),
    SECONDS(duration = 9.seconds, expected = "0:09"),
    MINUTES(duration = 4.minutes + 5.seconds, expected = "4:05"),
    HOURS(duration = 1.hours + 2.minutes + 9.seconds, expected = "1:02:09"),
}
