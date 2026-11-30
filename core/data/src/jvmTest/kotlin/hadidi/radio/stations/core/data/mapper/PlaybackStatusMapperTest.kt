package hadidi.radio.stations.core.data.mapper

import hadidi.radio.stations.core.domain.model.PlaybackStatus
import hadidi.radio.stations.core.player.AudioPlayerStatus
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class PlaybackStatusMapperTest :
    FunSpec({

        val playbackStatusMapper = PlaybackStatusMapper()

        PlayerStatusScenario.entries.forEach { scenario ->
            test("Given a player ${scenario.name}, When mapping its status, Then playback is ${scenario.expected}") {
                playbackStatusMapper.map(scenario.playerStatus) shouldBe scenario.expected
            }
        }
    })

private enum class PlayerStatusScenario(val playerStatus: AudioPlayerStatus, val expected: PlaybackStatus) {
    IDLE(playerStatus = AudioPlayerStatus.IDLE, expected = PlaybackStatus.PAUSED),
    BUFFERING(playerStatus = AudioPlayerStatus.BUFFERING, expected = PlaybackStatus.BUFFERING),
    PLAYING(playerStatus = AudioPlayerStatus.PLAYING, expected = PlaybackStatus.PLAYING),
    PAUSED(playerStatus = AudioPlayerStatus.PAUSED, expected = PlaybackStatus.PAUSED),
    FAILED(playerStatus = AudioPlayerStatus.FAILED, expected = PlaybackStatus.ERROR),
}
