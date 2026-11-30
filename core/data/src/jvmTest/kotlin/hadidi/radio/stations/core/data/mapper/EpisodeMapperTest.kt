package hadidi.radio.stations.core.data.mapper

import hadidi.radio.stations.core.domain.model.BrandId
import hadidi.radio.stations.core.network.RemoteEpisode
import hadidi.radio.stations.core.testing.anEpisode
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

class EpisodeMapperTest :
    FunSpec({

        val episodeMapper = EpisodeMapper()

        val remoteEpisode = RemoteEpisode(
            id = "EPISODE_1",
            title = "Le difficile parcours de PMA",
            showTitle = "Carnets de santé",
            audioUrl = "https://proxycast.radiofrance.fr/episode-1.mp3",
            durationSeconds = 1_759,
        )

        test("Given a podcast diffusion, When mapping it, Then it becomes an episode of the requested brand") {
            episodeMapper.map(remoteEpisode, brandId = BrandId("FRANCECULTURE")) shouldBe anEpisode()
        }

        test("Given a diffusion without audio file, When mapping it, Then it is dropped") {
            episodeMapper.map(remoteEpisode.copy(audioUrl = null), brandId = BrandId("FRANCECULTURE")).shouldBeNull()
        }
    })
