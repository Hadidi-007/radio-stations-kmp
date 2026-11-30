package hadidi.radio.stations.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import hadidi.radio.stations.core.designsystem.theme.BrandColors
import hadidi.radio.stations.core.designsystem.theme.RadioDimens

/**
 * List row of something that can be played (a station, an episode): artwork, the caller's texts, playback indicator.
 * The whole row is a single screen reader stop announcing the play/pause action and the playback state.
 */
@Composable
fun PlayableRow(
    playback: PlaybackVisual,
    artworkLabel: String,
    artworkColors: BrandColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val isActive = playback.isCurrent
    val background by animateColorAsState(
        targetValue = if (isActive) MaterialTheme.colorScheme.surfaceContainer else Color.Transparent,
        label = "playableRowBackground",
    )
    val stateDescription = playback.stateDescription()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = RadioDimens.SpacingS)
            .clip(MaterialTheme.shapes.medium)
            .background(background)
            .clickable(onClickLabel = playback.actionLabel(), role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) {
                if (stateDescription != null) this.stateDescription = stateDescription
            }
            .padding(RadioDimens.SpacingS),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RadioDimens.SpacingM),
    ) {
        StationArtwork(label = artworkLabel, colors = artworkColors)
        Column(modifier = Modifier.weight(1f), content = content)
        PlaybackIndicator(playback = playback)
    }
}
