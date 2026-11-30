package hadidi.radio.stations.core.network.mapper

import hadidi.radio.stations.core.network.RemoteEpisode
import hadidi.radio.stations.core.network.generated.LatestEpisodesQuery
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class RemoteEpisodeMapperTest :
    FunSpec({

        val remoteEpisodeMapper = RemoteEpisodeMapper()

        fun node(show: LatestEpisodesQuery.Show?, podcastEpisode: LatestEpisodesQuery.PodcastEpisode?) =
            LatestEpisodesQuery.Node(
                id = "EPISODE_1",
                title = "Le difficile parcours de PMA",
                show = show,
                podcastEpisode = podcastEpisode,
            )

        test("Given a diffusion published as a podcast, When mapping it, Then its show and audio file are kept") {
            val diffusion = node(
                show = LatestEpisodesQuery.Show(title = "Carnets de santé"),
                podcastEpisode = LatestEpisodesQuery.PodcastEpisode(
                    url = "https://proxycast.radiofrance.fr/episode-1.mp3",
                    duration = 1_759,
                ),
            )

            remoteEpisodeMapper.map(diffusion) shouldBe RemoteEpisode(
                id = "EPISODE_1",
                title = "Le difficile parcours de PMA",
                showTitle = "Carnets de santé",
                audioUrl = "https://proxycast.radiofrance.fr/episode-1.mp3",
                durationSeconds = 1_759,
            )
        }

        test("Given a diffusion without show nor podcast, When mapping it, Then those fields are empty") {
            val remoteEpisode = remoteEpisodeMapper.map(node(show = null, podcastEpisode = null))

            remoteEpisode.showTitle shouldBe null
            remoteEpisode.audioUrl shouldBe null
            remoteEpisode.durationSeconds shouldBe null
        }
    })
