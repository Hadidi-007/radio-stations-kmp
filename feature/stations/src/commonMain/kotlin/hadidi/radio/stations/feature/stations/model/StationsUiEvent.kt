package hadidi.radio.stations.feature.stations.model

internal sealed interface StationsUiEvent {

    data object Retry : StationsUiEvent

    data object Refresh : StationsUiEvent

    data class StationClicked(val stationId: String) : StationsUiEvent

    data class SectionExpansionToggled(val sectionId: String) : StationsUiEvent
}
