package hadidi.radio.stations.core.domain.model

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.seconds

class EpisodeTest :
    FunSpec({

        fun build(
            title: String = " Le difficile parcours de PMA ",
            showTitle: String? = " Carnets de santé ",
            audioUrl: String? = "https://proxycast.radiofrance.fr/episode.mp3",
            durationSeconds: Int? = 1_759,
        ): Episode? = buildEpisode(
            id = "EPISODE",
            brandId = "FRANCECULTURE",
            title = title,
            showTitle = showTitle,
            audioUrl = audioUrl,
            durationSeconds = durationSeconds,
        )

        test("Given a published podcast, When building an episode, Then texts are trimmed and the duration converted") {
            val episode = build().shouldNotBeNull()

            episode.title shouldBe "Le difficile parcours de PMA"
            episode.showTitle shouldBe "Carnets de santé"
            episode.duration shouldBe 1_759.seconds
        }

        InvalidEpisodeScenario.entries.forEach { scenario ->
            test("Given ${scenario.name}, When building an episode, Then no episode is built") {
                build(
                    title = scenario.title,
                    audioUrl = scenario.audioUrl,
                    durationSeconds = scenario.durationSeconds,
                ).shouldBeNull()
            }
        }
    })

private enum class InvalidEpisodeScenario(val title: String, val audioUrl: String?, val durationSeconds: Int?) {
    NOT_PUBLISHED_AS_PODCAST(title = "Title", audioUrl = null, durationSeconds = 60),
    INSECURE_AUDIO(title = "Title", audioUrl = "http://proxycast.radiofrance.fr/episode.mp3", durationSeconds = 60),
    UNKNOWN_DURATION(
        title = "Title",
        audioUrl = "https://proxycast.radiofrance.fr/episode.mp3",
        durationSeconds = null,
    ),
    EMPTY_DURATION(title = "Title", audioUrl = "https://proxycast.radiofrance.fr/episode.mp3", durationSeconds = 0),
    BLANK_TITLE(title = " ", audioUrl = "https://proxycast.radiofrance.fr/episode.mp3", durationSeconds = 60),
}
