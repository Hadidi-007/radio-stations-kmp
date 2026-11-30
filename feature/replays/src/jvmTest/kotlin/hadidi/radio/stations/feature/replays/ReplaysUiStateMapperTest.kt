package hadidi.radio.stations.feature.replays

import hadidi.radio.stations.core.designsystem.components.PlaybackVisual
import hadidi.radio.stations.core.domain.model.Episode
import hadidi.radio.stations.core.domain.model.EpisodeId
import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.model.PlaybackStatus
import hadidi.radio.stations.core.domain.model.ResumePoint
import hadidi.radio.stations.core.testing.aResumePoint
import hadidi.radio.stations.core.testing.anEpisode
import hadidi.radio.stations.core.testing.anEpisodePlayback
import hadidi.radio.stations.core.ui.mapper.ArtworkMapper
import hadidi.radio.stations.core.ui.mapper.PlaybackVisualMapper
import hadidi.radio.stations.feature.replays.model.EpisodeListUiState
import hadidi.radio.stations.feature.replays.model.EpisodeUiModel
import hadidi.radio.stations.feature.replays.model.ReplayChannelUiModel
import hadidi.radio.stations.feature.replays.model.ResumeUiModel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class ReplaysUiStateMapperTest :
    FunSpec({

        val replaysUiStateMapper = ReplaysUiStateMapper(ArtworkMapper(), PlaybackVisualMapper())

        val episode = anEpisode(id = "EPISODE_1", durationSeconds = 1_759)
        val otherEpisode = anEpisode(id = "EPISODE_2", audioUrl = "https://proxycast.radiofrance.fr/episode-2.mp3")

        fun build(
            catalog: EpisodesCatalog = EpisodesCatalog.Loaded(
                episodes = listOf(episode, otherEpisode),
                isRefreshing = false,
            ),
            playback: Playback = Playback.Idle,
            resumePoints: Map<EpisodeId, ResumePoint> = emptyMap(),
            selectedChannel: ReplayChannel = ReplayChannel.FRANCE_CULTURE,
        ) = replaysUiStateMapper.map(
            selectedChannel = selectedChannel,
            catalog = catalog,
            playback = playback,
            resumePoints = resumePoints,
        )

        fun Episode.row(
            playback: Playback = Playback.Idle,
            resumePoints: Map<EpisodeId, ResumePoint> = emptyMap(),
        ): EpisodeUiModel = build(
            catalog = EpisodesCatalog.Loaded(
                episodes = listOf(this, otherEpisode).distinctBy(Episode::id),
                isRefreshing = false,
            ),
            playback = playback,
            resumePoints = resumePoints,
        )
            .episodes
            .shouldBeInstanceOf<EpisodeListUiState.Content>()
            .episodes
            .single { row -> row.id == id.value }

        test(
            "Given any catalog, When mapping, Then every channel is listed in order with only the selected one flagged",
        ) {
            build(catalog = EpisodesCatalog.Loading).channels shouldContainExactly listOf(
                ReplayChannelUiModel(brandId = "FRANCEINTER", title = "France Inter", isSelected = false),
                ReplayChannelUiModel(brandId = "FRANCECULTURE", title = "France Culture", isSelected = true),
                ReplayChannelUiModel(brandId = "FRANCEINFO", title = "franceinfo", isSelected = false),
                ReplayChannelUiModel(brandId = "FRANCEMUSIQUE", title = "France Musique", isSelected = false),
            )
        }

        CatalogScenario.entries.forEach { scenario ->
            test("Given a catalog ${scenario.name}, When mapping, Then the list is ${scenario.expected}") {
                build(catalog = scenario.catalog).episodes shouldBe scenario.expected
            }
        }

        test("Given loaded episodes, When mapping, Then each row carries what the screen shows, in the same order") {
            val content = build(
                catalog = EpisodesCatalog.Loaded(episodes = listOf(episode, otherEpisode), isRefreshing = true),
            ).episodes.shouldBeInstanceOf<EpisodeListUiState.Content>()

            content.isRefreshing shouldBe true
            content.episodes.map(EpisodeUiModel::id) shouldContainExactly listOf("EPISODE_1", "EPISODE_2")
            content.episodes.first() shouldBe EpisodeUiModel(
                id = "EPISODE_1",
                title = episode.title,
                showTitle = episode.showTitle,
                durationMinutes = 29,
                artwork = ArtworkMapper().map(episode),
                playback = PlaybackVisual.NONE,
                resume = null,
            )
        }

        test("Given an episode shorter than a minute, When mapping, Then its duration still reads 1 min") {
            anEpisode(durationSeconds = 40).row().durationMinutes shouldBe 1
        }

        PlaybackScenario.entries.forEach { scenario ->
            test(
                "Given the episode ${scenario.name}, When mapping, Then its row shows ${scenario.expected} and the others nothing",
            ) {
                val playback = anEpisodePlayback(episode = episode, status = scenario.status)

                episode.row(playback = playback).playback shouldBe scenario.expected
                otherEpisode.row(playback = playback).playback shouldBe PlaybackVisual.NONE
            }
        }

        test("Given a replay left at 12 of 30 min, When mapping, Then only its row shows 18 min left and 40 % heard") {
            val resumePoints = mapOf(episode.id to aResumePoint(position = 12.minutes, duration = 30.minutes))

            episode.row(resumePoints = resumePoints).resume shouldBe
                ResumeUiModel(listenedFraction = 0.4f, remainingMinutes = 18)
            otherEpisode.row(resumePoints = resumePoints).resume shouldBe null
        }

        test("Given less than a minute left, When mapping, Then the remaining time still reads 1 min") {
            val resumePoints = mapOf(
                episode.id to aResumePoint(position = 30.minutes - 40.seconds, duration = 30.minutes),
            )

            episode.row(resumePoints = resumePoints).resume?.remainingMinutes shouldBe 1
        }
    })

private enum class CatalogScenario(val catalog: EpisodesCatalog, val expected: EpisodeListUiState) {
    LOADING(EpisodesCatalog.Loading, EpisodeListUiState.Loading),
    FAILED(EpisodesCatalog.Failed, EpisodeListUiState.Error),
    LOADED_EMPTY(EpisodesCatalog.Loaded(episodes = emptyList(), isRefreshing = false), EpisodeListUiState.Empty),
}

private enum class PlaybackScenario(val status: PlaybackStatus, val expected: PlaybackVisual) {
    PLAYING(PlaybackStatus.PLAYING, PlaybackVisual.PLAYING),
    BUFFERING(PlaybackStatus.BUFFERING, PlaybackVisual.BUFFERING),
    PAUSED(PlaybackStatus.PAUSED, PlaybackVisual.PAUSED),
    IN_ERROR(PlaybackStatus.ERROR, PlaybackVisual.ERROR),
}
