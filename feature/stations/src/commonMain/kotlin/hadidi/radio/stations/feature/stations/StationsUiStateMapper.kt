package hadidi.radio.stations.feature.stations

import hadidi.radio.stations.core.domain.model.Brand
import hadidi.radio.stations.core.domain.model.Playback
import hadidi.radio.stations.core.domain.model.Station
import hadidi.radio.stations.core.domain.model.StationKind
import hadidi.radio.stations.core.domain.model.stationsOf
import hadidi.radio.stations.core.ui.mapper.ArtworkMapper
import hadidi.radio.stations.core.ui.mapper.PlaybackVisualMapper
import hadidi.radio.stations.feature.stations.model.SectionExpansionUiModel
import hadidi.radio.stations.feature.stations.model.SectionHeaderUiModel
import hadidi.radio.stations.feature.stations.model.StationListUiState
import hadidi.radio.stations.feature.stations.model.StationSectionUiModel
import hadidi.radio.stations.feature.stations.model.StationUiModel
import hadidi.radio.stations.feature.stations.model.StationsUiState
import kotlinx.collections.immutable.toImmutableList

/**
 * Builds the single screen state: one "live" section gathering the main antennas, then one section
 * per brand for its web radios and its local radios. Long sections are collapsed by default.
 */
internal class StationsUiStateMapper(
    private val artworkMapper: ArtworkMapper,
    private val playbackVisualMapper: PlaybackVisualMapper,
) {

    fun map(catalog: StationsCatalog, playback: Playback, expandedSectionIds: Set<String>): StationsUiState =
        StationsUiState(list = catalog.toListUiState(playback, expandedSectionIds))

    private fun StationsCatalog.toListUiState(playback: Playback, expandedSectionIds: Set<String>): StationListUiState =
        when (this) {
            StationsCatalog.Loading -> StationListUiState.Loading

            StationsCatalog.Failed -> StationListUiState.Error

            is StationsCatalog.Loaded -> StationListUiState.Content(
                sections = buildSections(brands)
                    .map { section -> section.toUiModel(playback, isExpanded = section.id in expandedSectionIds) }
                    .toImmutableList(),
                isRefreshing = isRefreshing,
            )
        }

    private fun buildSections(brands: List<Brand>): List<Section> = buildList {
        add(
            Section(
                id = LIVE_SECTION_ID,
                header = SectionHeaderUiModel.Live,
                stations = brands.flatMap { brand -> brand.stationsOf(StationKind.LIVE) },
            ),
        )
        brands.forEach { brand ->
            add(
                Section(
                    id = "$WEB_RADIOS_SECTION_PREFIX${brand.id.value}",
                    header = SectionHeaderUiModel.WebRadios(brandTitle = brand.title),
                    stations = brand.stationsOf(StationKind.WEB_RADIO),
                ),
            )
        }
        brands.forEach { brand ->
            add(
                Section(
                    id = "$LOCAL_RADIOS_SECTION_PREFIX${brand.id.value}",
                    header = SectionHeaderUiModel.LocalRadios(brandTitle = brand.title),
                    stations = brand.stationsOf(StationKind.LOCAL_RADIO),
                ),
            )
        }
    }.filter { section -> section.stations.isNotEmpty() }

    private fun Section.toUiModel(playback: Playback, isExpanded: Boolean): StationSectionUiModel {
        val isExpandable = stations.size > COLLAPSIBLE_SECTION_THRESHOLD
        val visibleStations = if (isExpandable && !isExpanded) stations.take(COLLAPSED_STATION_COUNT) else stations
        return StationSectionUiModel(
            id = id,
            header = header,
            stations = visibleStations.map { station -> station.toUiModel(playback) }.toImmutableList(),
            expansion = when {
                !isExpandable -> SectionExpansionUiModel.NotExpandable
                isExpanded -> SectionExpansionUiModel.Expanded
                else -> SectionExpansionUiModel.Collapsed(totalCount = stations.size)
            },
        )
    }

    private fun Station.toUiModel(playback: Playback): StationUiModel = StationUiModel(
        id = id.value,
        title = title,
        subtitle = description,
        artwork = artworkMapper.map(this),
        playback = playbackVisualMapper.map(playback, this),
    )

    private data class Section(val id: String, val header: SectionHeaderUiModel, val stations: List<Station>)
}

internal const val LIVE_SECTION_ID = "live"
private const val WEB_RADIOS_SECTION_PREFIX = "web-radios-"
private const val LOCAL_RADIOS_SECTION_PREFIX = "local-radios-"
internal const val COLLAPSIBLE_SECTION_THRESHOLD = 6
internal const val COLLAPSED_STATION_COUNT = 4
