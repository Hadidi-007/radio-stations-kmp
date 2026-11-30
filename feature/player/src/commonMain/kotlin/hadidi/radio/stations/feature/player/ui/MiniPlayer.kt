package hadidi.radio.stations.feature.player.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import hadidi.radio.stations.core.designsystem.components.LiveBadge
import hadidi.radio.stations.core.designsystem.components.PlaybackVisual
import hadidi.radio.stations.core.designsystem.components.StationArtwork
import hadidi.radio.stations.core.designsystem.components.actionLabel
import hadidi.radio.stations.core.designsystem.components.stateDescription
import hadidi.radio.stations.core.designsystem.icons.RadioIcons
import hadidi.radio.stations.core.designsystem.theme.RadioDimens
import hadidi.radio.stations.feature.player.model.NowPlayingUiModel
import hadidi.radio.stations.feature.player.model.PlayerUiEvent
import hadidi.radio.stations.feature.player.resources.Res
import hadidi.radio.stations.feature.player.resources.player_buffering
import hadidi.radio.stations.feature.player.resources.player_close
import hadidi.radio.stations.feature.player.resources.player_error
import hadidi.radio.stations.feature.player.resources.player_live
import hadidi.radio.stations.feature.player.resources.player_open
import hadidi.radio.stations.feature.player.resources.player_paused
import hadidi.radio.stations.feature.player.resources.player_remaining_short
import hadidi.radio.stations.feature.player.resources.player_remaining_spoken
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun MiniPlayer(
    nowPlaying: NowPlayingUiModel,
    onExpand: () -> Unit,
    onEvent: (PlayerUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = RadioDimens.SpacingS, vertical = RadioDimens.SpacingXs),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = 6.dp,
    ) {
        Column {
            Row(
                modifier = Modifier
                    .clickable(
                        onClickLabel = stringResource(Res.string.player_open),
                        role = Role.Button,
                        onClick = onExpand,
                    )
                    .padding(
                        start = RadioDimens.SpacingM,
                        end = RadioDimens.SpacingXs,
                        top = RadioDimens.SpacingS,
                        bottom = RadioDimens.SpacingS,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(RadioDimens.SpacingM),
            ) {
                StationArtwork(
                    label = nowPlaying.artwork.label,
                    colors = nowPlaying.artwork.accent.colors(),
                    size = RadioDimens.ArtworkSizeSmall,
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = nowPlaying.title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    PlaybackStatusLine(nowPlaying = nowPlaying)
                }
                PlayPauseButton(nowPlaying = nowPlaying, onClick = { onEvent(PlayerUiEvent.TogglePlayback) })
                IconButton(onClick = { onEvent(PlayerUiEvent.Close) }) {
                    Icon(
                        imageVector = RadioIcons.Close,
                        contentDescription = stringResource(Res.string.player_close),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            nowPlaying.progress?.let { progress ->
                LinearProgressIndicator(
                    progress = { progress.fraction },
                    modifier = Modifier.fillMaxWidth().height(2.dp),
                    drawStopIndicator = {},
                    gapSize = 0.dp,
                )
            }
        }
    }
}

@Composable
internal fun PlayPauseButton(nowPlaying: NowPlayingUiModel, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val isBuffering = nowPlaying.playback == PlaybackVisual.BUFFERING
    val label = nowPlaying.playback.actionLabel()
    val state = nowPlaying.playback.stateDescription()
    FilledIconButton(
        onClick = onClick,
        modifier = modifier.semantics {
            contentDescription = label
            if (isBuffering && state != null) stateDescription = state
        },
    ) {
        if (isBuffering) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        } else {
            Icon(imageVector = if (nowPlaying.isOnAir) RadioIcons.Pause else RadioIcons.Play, contentDescription = null)
        }
    }
}

@Composable
internal fun PlaybackStatusLine(nowPlaying: NowPlayingUiModel) {
    val progress = nowPlaying.progress
    when {
        nowPlaying.playback == PlaybackVisual.ERROR -> StatusText(
            text = stringResource(Res.string.player_error),
            isError = true,
        )

        nowPlaying.playback == PlaybackVisual.BUFFERING -> StatusText(
            text = stringResource(Res.string.player_buffering),
        )

        progress != null -> StatusText(
            text = stringResource(Res.string.player_remaining_short, progress.remainingLabel),
            spokenText = stringResource(Res.string.player_remaining_spoken, progress.remainingMinutes),
        )

        nowPlaying.playback == PlaybackVisual.PLAYING -> LiveBadge(
            text = stringResource(Res.string.player_live),
            isPulsing = true,
        )

        else -> StatusText(text = stringResource(Res.string.player_paused))
    }
}

@Composable
private fun StatusText(text: String, isError: Boolean = false, spokenText: String? = null) {
    Text(
        text = text,
        modifier = if (spokenText == null) Modifier else Modifier.semantics { contentDescription = spokenText },
        style = MaterialTheme.typography.bodySmall,
        color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}
