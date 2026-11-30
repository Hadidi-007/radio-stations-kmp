package hadidi.radio.stations.feature.stations.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import hadidi.radio.stations.core.designsystem.components.PlayableRow
import hadidi.radio.stations.core.designsystem.components.isCurrent
import hadidi.radio.stations.feature.stations.model.StationUiModel

@Composable
internal fun StationRow(station: StationUiModel, onClick: () -> Unit, modifier: Modifier = Modifier) {
    PlayableRow(
        playback = station.playback,
        artworkLabel = station.artwork.label,
        artworkColors = station.artwork.accent.colors(),
        onClick = onClick,
        modifier = modifier,
    ) {
        Text(
            text = station.title,
            style = MaterialTheme.typography.titleMedium,
            color = if (station.playback.isCurrent) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        station.subtitle?.let { subtitle ->
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
