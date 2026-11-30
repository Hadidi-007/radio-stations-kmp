package hadidi.radio.stations.feature.stations.model

import kotlinx.collections.immutable.ImmutableList

internal data class StationSectionUiModel(
    val id: String,
    val header: SectionHeaderUiModel,
    val stations: ImmutableList<StationUiModel>,
    val expansion: SectionExpansionUiModel,
)

/** Wording is resolved by the view layer, which owns the localized resources. */
internal sealed interface SectionHeaderUiModel {

    data object Live : SectionHeaderUiModel

    data class WebRadios(val brandTitle: String) : SectionHeaderUiModel

    data class LocalRadios(val brandTitle: String) : SectionHeaderUiModel
}

internal sealed interface SectionExpansionUiModel {

    data object NotExpandable : SectionExpansionUiModel

    data class Collapsed(val totalCount: Int) : SectionExpansionUiModel

    data object Expanded : SectionExpansionUiModel
}
