package hadidi.radio.stations.core.designsystem.components

import androidx.compose.runtime.Composable
import hadidi.radio.stations.core.designsystem.resources.Res
import hadidi.radio.stations.core.designsystem.resources.playback_pause
import hadidi.radio.stations.core.designsystem.resources.playback_play
import hadidi.radio.stations.core.designsystem.resources.playback_state_buffering
import hadidi.radio.stations.core.designsystem.resources.playback_state_error
import hadidi.radio.stations.core.designsystem.resources.playback_state_paused
import hadidi.radio.stations.core.designsystem.resources.playback_state_playing
import org.jetbrains.compose.resources.stringResource

/** What a screen reader says about the item's playback; `null` when the item is not the one being played. */
@Composable
fun PlaybackVisual.stateDescription(): String? = when (this) {
    PlaybackVisual.NONE -> null
    PlaybackVisual.BUFFERING -> stringResource(Res.string.playback_state_buffering)
    PlaybackVisual.PLAYING -> stringResource(Res.string.playback_state_playing)
    PlaybackVisual.PAUSED -> stringResource(Res.string.playback_state_paused)
    PlaybackVisual.ERROR -> stringResource(Res.string.playback_state_error)
}

/** Label of the play/pause action: what a tap on the item or the control does next. */
@Composable
fun PlaybackVisual.actionLabel(): String =
    stringResource(if (isOnAir) Res.string.playback_pause else Res.string.playback_play)
