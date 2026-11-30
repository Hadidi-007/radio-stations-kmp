package hadidi.radio.stations.feature.player.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import hadidi.radio.stations.feature.player.PlayerViewModel
import hadidi.radio.stations.feature.player.model.PlayerUiEvent
import hadidi.radio.stations.feature.player.model.PlayerUiState
import org.koin.compose.viewmodel.koinViewModel

/**
 * Player shared by every tab: a mini player above the navigation bar that expands into a full player
 * (progress bar and skip buttons for replays). Hidden while nothing is loaded.
 */
@Composable
fun PlayerBar(modifier: Modifier = Modifier) {
    val viewModel = koinViewModel<PlayerViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    PlayerBarContent(state = state, onEvent = viewModel::onEvent, modifier = modifier)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlayerBarContent(state: PlayerUiState, onEvent: (PlayerUiEvent) -> Unit, modifier: Modifier = Modifier) {
    var isExpanded by rememberSaveable { mutableStateOf(false) }
    val nowPlaying = state.nowPlaying
    // Keeps the last item so that the exit animation shrinks the real mini player, not an empty box.
    var lastNowPlaying by remember { mutableStateOf(nowPlaying) }
    if (nowPlaying != null) lastNowPlaying = nowPlaying
    LaunchedEffect(nowPlaying == null) {
        if (nowPlaying == null) isExpanded = false
    }
    AnimatedVisibility(
        visible = nowPlaying != null,
        enter = expandVertically(),
        exit = shrinkVertically(),
        modifier = modifier,
    ) {
        lastNowPlaying?.let { shown ->
            MiniPlayer(
                nowPlaying = shown,
                onExpand = { isExpanded = true },
                onEvent = onEvent,
            )
        }
    }
    if (isExpanded && nowPlaying != null) {
        ModalBottomSheet(
            onDismissRequest = { isExpanded = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            FullPlayer(nowPlaying = nowPlaying, onEvent = onEvent)
        }
    }
}
