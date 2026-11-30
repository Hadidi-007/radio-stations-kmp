package hadidi.radio.stations.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import hadidi.radio.stations.core.designsystem.icons.RadioIcons

/** Purely decorative: the playback state is announced through the row semantics. */
@Composable
fun PlaybackIndicator(playback: PlaybackVisual, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(24.dp), contentAlignment = Alignment.Center) {
        when (playback) {
            PlaybackVisual.NONE -> Icon(
                imageVector = RadioIcons.Play,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            PlaybackVisual.BUFFERING -> CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.primary,
            )

            PlaybackVisual.PLAYING,
            PlaybackVisual.PAUSED,
            -> EqualizerIndicator(
                color = MaterialTheme.colorScheme.primary,
                isAnimated = playback == PlaybackVisual.PLAYING,
            )

            PlaybackVisual.ERROR -> Icon(
                imageVector = RadioIcons.SignalOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
            )
        }
    }
}

enum class PlaybackVisual {
    NONE,
    BUFFERING,
    PLAYING,
    PAUSED,
    ERROR,
}

/** Playing or about to: the play/pause control offers to pause. */
val PlaybackVisual.isOnAir: Boolean
    get() = this == PlaybackVisual.PLAYING || this == PlaybackVisual.BUFFERING

/** The item is the one loaded in the player, whatever its state: its row is highlighted. */
val PlaybackVisual.isCurrent: Boolean
    get() = this != PlaybackVisual.NONE
