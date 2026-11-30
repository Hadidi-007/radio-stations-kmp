package hadidi.radio.stations.feature.replays.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import hadidi.radio.stations.core.designsystem.components.ListItemPlaceholder
import hadidi.radio.stations.core.designsystem.components.MessageState
import hadidi.radio.stations.core.designsystem.icons.RadioIcons
import hadidi.radio.stations.core.designsystem.theme.RadioDimens
import hadidi.radio.stations.feature.replays.ReplaysViewModel
import hadidi.radio.stations.feature.replays.model.EpisodeListUiState
import hadidi.radio.stations.feature.replays.model.ReplayChannelUiModel
import hadidi.radio.stations.feature.replays.model.ReplaysUiEvent
import hadidi.radio.stations.feature.replays.model.ReplaysUiState
import hadidi.radio.stations.feature.replays.resources.Res
import hadidi.radio.stations.feature.replays.resources.replays_empty_message
import hadidi.radio.stations.feature.replays.resources.replays_empty_title
import hadidi.radio.stations.feature.replays.resources.replays_error_message
import hadidi.radio.stations.feature.replays.resources.replays_error_title
import hadidi.radio.stations.feature.replays.resources.replays_refresh
import hadidi.radio.stations.feature.replays.resources.replays_retry
import hadidi.radio.stations.feature.replays.resources.replays_title
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ReplaysScreen(modifier: Modifier = Modifier) {
    val viewModel = koinViewModel<ReplaysViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    ReplaysScreenContent(state = state, onEvent = viewModel::onEvent, modifier = modifier)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ReplaysScreenContent(
    state: ReplaysUiState,
    onEvent: (ReplaysUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets(0),
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.replays_title),
                        style = MaterialTheme.typography.headlineLarge,
                    )
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
            )
        },
    ) { contentPadding ->
        Column(modifier = Modifier.padding(contentPadding)) {
            ChannelSelector(
                channels = state.channels,
                onSelect = { brandId -> onEvent(ReplaysUiEvent.ChannelSelected(brandId)) },
            )
            AnimatedContent(
                targetState = state.episodes,
                contentKey = { episodes -> episodes::class },
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "episodes",
            ) { episodes ->
                when (episodes) {
                    EpisodeListUiState.Loading -> LazyColumn(userScrollEnabled = false) {
                        items(PLACEHOLDER_COUNT) { ListItemPlaceholder() }
                    }

                    EpisodeListUiState.Error -> MessageState(
                        icon = RadioIcons.SignalOff,
                        title = stringResource(Res.string.replays_error_title),
                        message = stringResource(Res.string.replays_error_message),
                        actionLabel = stringResource(Res.string.replays_retry),
                        onAction = { onEvent(ReplaysUiEvent.Retry) },
                    )

                    EpisodeListUiState.Empty -> MessageState(
                        icon = RadioIcons.Replays,
                        title = stringResource(Res.string.replays_empty_title),
                        message = stringResource(Res.string.replays_empty_message),
                        actionLabel = stringResource(Res.string.replays_refresh),
                        onAction = { onEvent(ReplaysUiEvent.Refresh) },
                    )

                    is EpisodeListUiState.Content -> EpisodeList(content = episodes, onEvent = onEvent)
                }
            }
        }
    }
}

@Composable
private fun ChannelSelector(channels: ImmutableList<ReplayChannelUiModel>, onSelect: (String) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = RadioDimens.SpacingL),
        horizontalArrangement = Arrangement.spacedBy(RadioDimens.SpacingS),
    ) {
        items(channels, key = { channel -> channel.brandId }) { channel ->
            FilterChip(
                selected = channel.isSelected,
                onClick = { onSelect(channel.brandId) },
                label = { Text(text = channel.title) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EpisodeList(content: EpisodeListUiState.Content, onEvent: (ReplaysUiEvent) -> Unit) {
    PullToRefreshBox(isRefreshing = content.isRefreshing, onRefresh = { onEvent(ReplaysUiEvent.Refresh) }) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = RadioDimens.SpacingS),
        ) {
            items(content.episodes, key = { episode -> episode.id }) { episode ->
                EpisodeRow(
                    episode = episode,
                    onClick = { onEvent(ReplaysUiEvent.EpisodeClicked(episode.id)) },
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }
}

private const val PLACEHOLDER_COUNT = 8
