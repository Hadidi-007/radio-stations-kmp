package hadidi.radio.stations.feature.player.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import hadidi.radio.stations.core.designsystem.components.StationArtwork
import hadidi.radio.stations.core.designsystem.icons.RadioIcons
import hadidi.radio.stations.core.designsystem.theme.RadioDimens
import hadidi.radio.stations.core.domain.model.SEEK_STEP
import hadidi.radio.stations.feature.player.model.NowPlayingUiModel
import hadidi.radio.stations.feature.player.model.PlayerUiEvent
import hadidi.radio.stations.feature.player.model.ProgressUiModel
import hadidi.radio.stations.feature.player.resources.Res
import hadidi.radio.stations.feature.player.resources.player_progress
import hadidi.radio.stations.feature.player.resources.player_progress_state
import hadidi.radio.stations.feature.player.resources.player_remaining_short
import hadidi.radio.stations.feature.player.resources.player_skip_back
import hadidi.radio.stations.feature.player.resources.player_skip_forward
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs
import kotlin.time.Duration.Companion.seconds

@Composable
internal fun FullPlayer(
    nowPlaying: NowPlayingUiModel,
    onEvent: (PlayerUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            // Landscape or large font sizes: the controls must stay reachable in the sheet.
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = RadioDimens.SpacingXl, vertical = RadioDimens.SpacingL),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(RadioDimens.SpacingL),
    ) {
        StationArtwork(
            label = nowPlaying.artwork.label,
            colors = nowPlaying.artwork.accent.colors(),
            size = 200.dp,
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(RadioDimens.SpacingXs),
        ) {
            Text(
                text = nowPlaying.title,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            nowPlaying.subtitle?.let { subtitle ->
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            PlaybackStatusLine(nowPlaying = nowPlaying)
        }
        nowPlaying.progress?.let { progress ->
            ProgressBar(progress = progress, onSeek = { fraction -> onEvent(PlayerUiEvent.SeekTo(fraction)) })
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RadioDimens.SpacingXl),
        ) {
            if (nowPlaying.progress != null) {
                SkipButton(isForward = false, onClick = { onEvent(PlayerUiEvent.SkipBackward) })
            }
            PlayPauseButton(
                nowPlaying = nowPlaying,
                onClick = { onEvent(PlayerUiEvent.TogglePlayback) },
                modifier = Modifier.size(72.dp),
            )
            if (nowPlaying.progress != null) {
                SkipButton(isForward = true, onClick = { onEvent(PlayerUiEvent.SkipForward) })
            }
        }
    }
}

/**
 * While the thumb is dragged the bar follows the finger, not the player: the seek is only sent on
 * release, so that a drag does not flood the player with seek commands. The released value then stays
 * on screen until the player reports a close position (or a timeout), so that the thumb does not jump back.
 */
@Composable
private fun ProgressBar(progress: ProgressUiModel, onSeek: (Float) -> Unit) {
    var draggedFraction by remember { mutableStateOf<Float?>(null) }
    var pendingSeekFraction by remember { mutableStateOf<Float?>(null) }
    LaunchedEffect(progress.fraction) {
        val pending = pendingSeekFraction ?: return@LaunchedEffect
        if (abs(progress.fraction - pending) < SEEK_CONFIRMATION_TOLERANCE) pendingSeekFraction = null
    }
    LaunchedEffect(pendingSeekFraction) {
        if (pendingSeekFraction != null) {
            delay(SEEK_CONFIRMATION_TIMEOUT)
            pendingSeekFraction = null
        }
    }
    val description = stringResource(Res.string.player_progress)
    val position = stringResource(Res.string.player_progress_state, progress.elapsedLabel, progress.remainingLabel)
    Column(modifier = Modifier.fillMaxWidth()) {
        Slider(
            value = draggedFraction ?: pendingSeekFraction ?: progress.fraction,
            onValueChange = { fraction -> draggedFraction = fraction },
            onValueChangeFinished = {
                draggedFraction?.let { fraction ->
                    pendingSeekFraction = fraction
                    onSeek(fraction)
                }
                draggedFraction = null
            },
            modifier = Modifier.semantics {
                contentDescription = description
                stateDescription = position
            },
        )
        Row(
            modifier = Modifier.fillMaxWidth().clearAndSetSemantics {},
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = progress.elapsedLabel, style = MaterialTheme.typography.labelMedium)
            Text(
                text = stringResource(Res.string.player_remaining_short, progress.remainingLabel),
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

@Composable
private fun SkipButton(isForward: Boolean, onClick: () -> Unit) {
    val seconds = SEEK_STEP.inWholeSeconds.toInt()
    val label = stringResource(if (isForward) Res.string.player_skip_forward else Res.string.player_skip_back, seconds)
    IconButton(onClick = onClick, modifier = Modifier.size(RadioDimens.ArtworkSize)) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = RadioIcons.SkipBack,
                contentDescription = label,
                modifier = Modifier
                    .size(RadioDimens.IconSizeLarge)
                    .graphicsLayer { scaleX = if (isForward) -1f else 1f },
            )
            Text(
                text = seconds.toString(),
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier
                    .padding(top = RadioDimens.SpacingXs)
                    .clearAndSetSemantics {},
            )
        }
    }
}

private const val SEEK_CONFIRMATION_TOLERANCE = 0.01f
private val SEEK_CONFIRMATION_TIMEOUT = 1.seconds
