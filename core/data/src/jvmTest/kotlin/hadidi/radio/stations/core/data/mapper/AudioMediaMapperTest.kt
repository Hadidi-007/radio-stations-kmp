package hadidi.radio.stations.core.data.mapper

import hadidi.radio.stations.core.player.AudioMedia
import hadidi.radio.stations.core.testing.anEpisode
import hadidi.radio.stations.core.testing.franceInter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class AudioMediaMapperTest :
    FunSpec({

        val audioMediaMapper = AudioMediaMapper()

        test("Given a station, When mapping it, Then it becomes a live media described by the station") {
            audioMediaMapper.map(franceInter()) shouldBe AudioMedia(
                id = "FRANCEINTER",
                title = "France Inter",
                subtitle = "Le direct de France Inter",
                url = "https://icecast.radiofrance.fr/franceinter-midfi.mp3",
                isLive = true,
            )
        }

        test("Given an episode, When mapping it, Then it becomes a seekable media titled after its show") {
            val episode = anEpisode()

            audioMediaMapper.map(episode) shouldBe AudioMedia(
                id = "EPISODE_1",
                title = episode.title,
                subtitle = "Carnets de santé",
                url = episode.streamUrl,
                isLive = false,
            )
        }
    })
