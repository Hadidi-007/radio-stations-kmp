package hadidi.radio.stations.feature.stations.model

import hadidi.radio.stations.core.designsystem.components.PlaybackVisual
import hadidi.radio.stations.core.ui.ArtworkUiModel

internal data class StationUiModel(
    val id: String,
    val title: String,
    val subtitle: String?,
    val artwork: ArtworkUiModel,
    val playback: PlaybackVisual,
)
