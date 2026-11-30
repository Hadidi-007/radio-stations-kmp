package hadidi.radio.stations.feature.stations

import hadidi.radio.stations.core.designsystem.components.PlaybackVisual
import hadidi.radio.stations.core.designsystem.theme.BrandAccent
import hadidi.radio.stations.core.domain.model.Brand
import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.model.PlaybackStatus
import hadidi.radio.stations.core.domain.model.StationKind
import hadidi.radio.stations.core.testing.aBrand
import hadidi.radio.stations.core.testing.aStation
import hadidi.radio.stations.core.testing.anActivePlayback
import hadidi.radio.stations.core.testing.franceInter
import hadidi.radio.stations.core.ui.ArtworkUiModel
import hadidi.radio.stations.core.ui.mapper.ArtworkMapper
import hadidi.radio.stations.core.ui.mapper.PlaybackVisualMapper
import hadidi.radio.stations.feature.stations.model.SectionExpansionUiModel
import hadidi.radio.stations.feature.stations.model.SectionHeaderUiModel
import hadidi.radio.stations.feature.stations.model.StationListUiState
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class StationsUiStateMapperTest :
    FunSpec({

        val stationsUiStateMapper = StationsUiStateMapper(ArtworkMapper(), PlaybackVisualMapper())

        val franceInterBrand = aBrand(
            stations = listOf(
                franceInter(),
                aStation(id = "INTER_MUSIQUE", kind = StationKind.WEB_RADIO, title = "La musique d'Inter"),
            ),
        )
        val iciBrand = aBrand(
            id = "FRANCEBLEU",
            title = "ICI",
            stations = (1..LOCAL_RADIO_COUNT).map { index ->
                aStation(
                    id = "ICI_$index",
                    brandId = "FRANCEBLEU",
                    kind = StationKind.LOCAL_RADIO,
                    title = "ICI $index",
                )
            },
        )

        fun mapContent(
            brands: List<Brand> = listOf(franceInterBrand, iciBrand),
            playback: Playback = Playback.Idle,
            expandedSectionIds: Set<String> = emptySet(),
        ): StationListUiState.Content = stationsUiStateMapper.map(
            catalog = StationsCatalog.Loaded(brands = brands, isRefreshing = false),
            playback = playback,
            expandedSectionIds = expandedSectionIds,
        ).list.shouldBeInstanceOf<StationListUiState.Content>()

        test("Given brands, When mapping, Then sections are live first, then web radios, then local radios") {
            mapContent().sections.map { section -> section.header } shouldBe listOf(
                SectionHeaderUiModel.Live,
                SectionHeaderUiModel.WebRadios(brandTitle = "France Inter"),
                SectionHeaderUiModel.LocalRadios(brandTitle = "ICI"),
            )
        }

        test("Given a long section, When it is not expanded, Then it is collapsed to its first stations") {
            val localSection = mapContent().sections.last()

            localSection.stations.size shouldBe COLLAPSED_STATION_COUNT
            localSection.expansion shouldBe SectionExpansionUiModel.Collapsed(totalCount = LOCAL_RADIO_COUNT)
        }

        test("Given a long section, When it is expanded, Then every station is shown") {
            val localSection = mapContent(expandedSectionIds = setOf("local-radios-FRANCEBLEU")).sections.last()

            localSection.stations.size shouldBe LOCAL_RADIO_COUNT
            localSection.expansion shouldBe SectionExpansionUiModel.Expanded
        }

        test("Given a short section, When mapping, Then it is not expandable") {
            mapContent().sections.first().expansion shouldBe SectionExpansionUiModel.NotExpandable
        }

        test(
            "Given a station buffering, When mapping, Then only its row shows the playback",
        ) {
            val state = stationsUiStateMapper.map(
                catalog = StationsCatalog.Loaded(brands = listOf(franceInterBrand), isRefreshing = false),
                playback = anActivePlayback(status = PlaybackStatus.BUFFERING),
                expandedSectionIds = emptySet(),
            )

            val indicators = state.list.shouldBeInstanceOf<StationListUiState.Content>()
                .sections.flatMap { section -> section.stations }
                .associate { station -> station.id to station.playback }
            indicators shouldBe mapOf(
                "FRANCEINTER" to PlaybackVisual.BUFFERING,
                "INTER_MUSIQUE" to PlaybackVisual.NONE,
            )
        }

        test("Given an unknown brand, When mapping, Then the artwork falls back to the title initials") {
            val brand = aBrand(
                id = "NEW",
                title = "Nouvelle Radio",
                stations = listOf(aStation(id = "NEW", brandId = "NEW", title = "Nouvelle Radio")),
            )

            mapContent(brands = listOf(brand)).sections.single().stations.single().artwork shouldBe
                ArtworkUiModel(label = "NR", accent = BrandAccent.OTHER)
        }

        CatalogScenario.entries.forEach { scenario ->
            test(
                "Given catalog ${scenario.name}, When mapping, Then list is ${scenario.expected}",
            ) {
                val state = stationsUiStateMapper.map(
                    catalog = scenario.catalog,
                    playback = Playback.Idle,
                    expandedSectionIds = emptySet(),
                )

                state.list shouldBe scenario.expected
            }
        }
    })

private const val LOCAL_RADIO_COUNT = 10

private enum class CatalogScenario(val catalog: StationsCatalog, val expected: StationListUiState) {
    LOADING(catalog = StationsCatalog.Loading, expected = StationListUiState.Loading),
    FAILED(catalog = StationsCatalog.Failed, expected = StationListUiState.Error),
}
