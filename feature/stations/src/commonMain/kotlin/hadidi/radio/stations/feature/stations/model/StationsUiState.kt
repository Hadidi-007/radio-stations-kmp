package hadidi.radio.stations.feature.stations.model

import kotlinx.collections.immutable.ImmutableList

internal data class StationsUiState(val list: StationListUiState)

internal sealed interface StationListUiState {

    data object Loading : StationListUiState

    data object Error : StationListUiState

    data class Content(val sections: ImmutableList<StationSectionUiModel>, val isRefreshing: Boolean) :
        StationListUiState
}
