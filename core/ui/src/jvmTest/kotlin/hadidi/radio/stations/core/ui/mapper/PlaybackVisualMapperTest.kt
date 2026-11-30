package hadidi.radio.stations.core.ui.mapper

import hadidi.radio.stations.core.designsystem.components.PlaybackVisual
import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.model.PlaybackStatus
import hadidi.radio.stations.core.testing.aStation
import hadidi.radio.stations.core.testing.anActivePlayback
import hadidi.radio.stations.core.testing.fipRock
import hadidi.radio.stations.core.testing.franceInter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class PlaybackVisualMapperTest :
    FunSpec({

        val playbackVisualMapper = PlaybackVisualMapper()

        test("Given nothing loaded, When asking the visual of a station, Then it is NONE") {
            playbackVisualMapper.map(Playback.Idle, franceInter()) shouldBe PlaybackVisual.NONE
        }

        test("Given another station loaded, When asking the visual of a station, Then it is NONE") {
            playbackVisualMapper.map(anActivePlayback(station = fipRock()), franceInter()) shouldBe PlaybackVisual.NONE
        }

        PlaybackStatus.entries.forEach { status ->
            test("Given the station loaded and $status, When asking its visual, Then it reflects the status") {
                playbackVisualMapper.map(
                    anActivePlayback(status = status),
                    franceInter(),
                ) shouldBe playbackVisualMapper.map(status)
            }
        }

        test(
            "Given the loaded station refreshed with a new description, When asking its visual, Then it is still matched by id",
        ) {
            val refreshed = aStation(description = "Nouvelle signature")

            playbackVisualMapper.map(
                anActivePlayback(status = PlaybackStatus.PLAYING),
                refreshed,
            ) shouldBe PlaybackVisual.PLAYING
        }
    })
