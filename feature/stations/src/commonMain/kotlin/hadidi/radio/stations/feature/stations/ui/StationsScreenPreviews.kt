package hadidi.radio.stations.feature.stations.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import hadidi.radio.stations.core.designsystem.components.PlaybackVisual
import hadidi.radio.stations.core.designsystem.theme.BrandAccent
import hadidi.radio.stations.core.designsystem.theme.RadioTheme
import hadidi.radio.stations.core.ui.ArtworkUiModel
import hadidi.radio.stations.feature.stations.model.SectionExpansionUiModel
import hadidi.radio.stations.feature.stations.model.SectionHeaderUiModel
import hadidi.radio.stations.feature.stations.model.StationListUiState
import hadidi.radio.stations.feature.stations.model.StationSectionUiModel
import hadidi.radio.stations.feature.stations.model.StationUiModel
import hadidi.radio.stations.feature.stations.model.StationsUiState
import kotlinx.collections.immutable.persistentListOf

@Preview
@Composable
private fun StationsContentLightPreview() {
    RadioTheme(darkTheme = false) {
        StationsScreenContent(state = PreviewContentState, onEvent = {})
    }
}

@Preview
@Composable
private fun StationsContentDarkPreview() {
    RadioTheme(darkTheme = true) {
        StationsScreenContent(state = PreviewContentState, onEvent = {})
    }
}

@Preview
@Composable
private fun StationsLoadingPreview() {
    RadioTheme {
        StationsScreenContent(
            state = StationsUiState(list = StationListUiState.Loading),
            onEvent = {},
        )
    }
}

@Preview
@Composable
private fun StationsErrorPreview() {
    RadioTheme {
        StationsScreenContent(state = StationsUiState(list = StationListUiState.Error), onEvent = {})
    }
}

private val InterArtwork = ArtworkUiModel(label = "inter", accent = BrandAccent.FRANCE_INTER)
private val FipArtwork = ArtworkUiModel(label = "fip", accent = BrandAccent.FIP)

private val PreviewContentState = StationsUiState(
    list = StationListUiState.Content(
        sections = persistentListOf(
            StationSectionUiModel(
                id = "live",
                header = SectionHeaderUiModel.Live,
                stations = persistentListOf(
                    StationUiModel(
                        id = "FRANCEINTER",
                        title = "France Inter",
                        subtitle = "Le direct de France Inter",
                        artwork = InterArtwork,
                        playback = PlaybackVisual.PLAYING,
                    ),
                    StationUiModel(
                        id = "FIP",
                        title = "FIP",
                        subtitle = "La radio la plus éclectique du monde",
                        artwork = FipArtwork,
                        playback = PlaybackVisual.NONE,
                    ),
                ),
                expansion = SectionExpansionUiModel.NotExpandable,
            ),
            StationSectionUiModel(
                id = "web-radios-FIP",
                header = SectionHeaderUiModel.WebRadios(brandTitle = "FIP"),
                stations = persistentListOf(
                    StationUiModel(
                        id = "FIP_ROCK",
                        title = "FIP Rock",
                        subtitle = null,
                        artwork = FipArtwork,
                        playback = PlaybackVisual.NONE,
                    ),
                ),
                expansion = SectionExpansionUiModel.Collapsed(totalCount = 12),
            ),
        ),
        isRefreshing = false,
    ),
)
