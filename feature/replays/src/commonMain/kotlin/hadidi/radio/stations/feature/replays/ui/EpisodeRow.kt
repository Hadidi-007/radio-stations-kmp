package hadidi.radio.stations.feature.replays.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import hadidi.radio.stations.core.designsystem.components.PlayableRow
import hadidi.radio.stations.core.designsystem.components.isCurrent
import hadidi.radio.stations.core.designsystem.theme.RadioDimens
import hadidi.radio.stations.feature.replays.model.EpisodeUiModel
import hadidi.radio.stations.feature.replays.resources.Res
import hadidi.radio.stations.feature.replays.resources.replays_duration_minutes
import hadidi.radio.stations.feature.replays.resources.replays_remaining_minutes
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun EpisodeRow(episode: EpisodeUiModel, onClick: () -> Unit, modifier: Modifier = Modifier) {
    PlayableRow(
        playback = episode.playback,
        artworkLabel = episode.artwork.label,
        artworkColors = episode.artwork.accent.colors(),
        onClick = onClick,
        modifier = modifier,
    ) {
        episode.showTitle?.let { show ->
            Text(
                text = show.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = episode.title,
            style = MaterialTheme.typography.titleSmall,
            color = if (episode.playback.isCurrent) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        val resume = episode.resume
        Text(
            text = if (resume == null) {
                stringResource(Res.string.replays_duration_minutes, episode.durationMinutes)
            } else {
                stringResource(Res.string.replays_remaining_minutes, resume.remainingMinutes)
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (resume != null) {
            // Decorative: the remaining time above already says it, and the row must stay a single screen reader stop.
            LinearProgressIndicator(
                progress = { resume.listenedFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = RadioDimens.SpacingXs)
                    .height(3.dp)
                    .clearAndSetSemantics {},
                drawStopIndicator = {},
                gapSize = 0.dp,
            )
        }
    }
}
