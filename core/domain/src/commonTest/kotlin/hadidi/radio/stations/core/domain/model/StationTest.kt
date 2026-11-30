package hadidi.radio.stations.core.domain.model

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

class StationTest :
    FunSpec({

        fun build(
            title: String = " France Inter ",
            description: String? = " Le direct ",
            streamUrl: String? = "https://icecast.radiofrance.fr/franceinter-midfi.mp3",
        ): Station? = buildStation(
            id = "FRANCEINTER",
            brandId = "FRANCEINTER",
            kind = StationKind.LIVE,
            title = title,
            description = description,
            streamUrl = streamUrl,
        )

        test("Given a secure stream, When building a station, Then texts are trimmed") {
            val station = build().shouldNotBeNull()

            station.title shouldBe "France Inter"
            station.description shouldBe "Le direct"
        }

        InvalidStationScenario.entries.forEach { scenario ->
            test("Given ${scenario.name}, When building a station, Then no station is built") {
                build(title = scenario.title, streamUrl = scenario.streamUrl).shouldBeNull()
            }
        }

        DescriptionScenario.entries.forEach { scenario ->
            test(
                "Given description ${scenario.name}, When building a station, Then description is ${scenario.expected}",
            ) {
                build(
                    title = "Mouv'",
                    description = scenario.description,
                ).shouldNotBeNull().description shouldBe scenario.expected
            }
        }
    })

private enum class InvalidStationScenario(val title: String, val streamUrl: String?) {
    MISSING_STREAM(title = "France Inter", streamUrl = null),
    BLANK_STREAM(title = "France Inter", streamUrl = "  "),
    INSECURE_STREAM(title = "France Inter", streamUrl = "http://icecast.radiofrance.fr/franceinter-midfi.mp3"),
    BLANK_TITLE(title = " ", streamUrl = "https://icecast.radiofrance.fr/franceinter-midfi.mp3"),
}

private enum class DescriptionScenario(val description: String?, val expected: String?) {
    MISSING(description = null, expected = null),
    BLANK(description = "  ", expected = null),
    REPEATING_TITLE(description = "Mouv’", expected = null),
    MEANINGFUL(description = "La radio hip-hop", expected = "La radio hip-hop"),
}
