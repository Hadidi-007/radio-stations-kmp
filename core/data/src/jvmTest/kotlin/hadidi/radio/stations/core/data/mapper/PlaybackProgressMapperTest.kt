package hadidi.radio.stations.core.data.mapper

import hadidi.radio.stations.core.player.AudioProgress
import hadidi.radio.stations.core.testing.aPlaybackProgress
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class PlaybackProgressMapperTest :
    FunSpec({

        val playbackProgressMapper = PlaybackProgressMapper()

        test("Given a player position in milliseconds, When mapping it, Then playback progress uses durations") {
            playbackProgressMapper.map(AudioProgress(positionMillis = 90_000, durationMillis = 1_800_000)) shouldBe
                aPlaybackProgress(position = 90.seconds, duration = 30.minutes)
        }

        test("Given a player that does not know the duration yet, When mapping it, Then there is no progress") {
            playbackProgressMapper.map(AudioProgress(positionMillis = 0, durationMillis = 0)).shouldBeNull()
        }
    })
