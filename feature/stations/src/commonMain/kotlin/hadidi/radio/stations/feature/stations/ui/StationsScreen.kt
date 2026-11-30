package hadidi.radio.stations.feature.stations.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import hadidi.radio.stations.core.designsystem.theme.RadioDimens
import hadidi.radio.stations.feature.stations.StationsViewModel
import hadidi.radio.stations.feature.stations.model.StationListUiState
import hadidi.radio.stations.feature.stations.model.StationsUiEvent
import hadidi.radio.stations.feature.stations.model.StationsUiState
import hadidi.radio.stations.feature.stations.resources.Res
import hadidi.radio.stations.feature.stations.resources.stations_title
import hadidi.radio.stations.feature.stations.ui.components.SectionExpansionButton
import hadidi.radio.stations.feature.stations.ui.components.SectionHeader
import hadidi.radio.stations.feature.stations.ui.components.StationRow
import hadidi.radio.stations.feature.stations.ui.components.StationsError
import hadidi.radio.stations.feature.stations.ui.components.StationsLoading
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun StationsScreen(modifier: Modifier = Modifier) {
    val viewModel = koinViewModel<StationsViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    StationsScreenContent(
        state = state,
        onEvent = viewModel::onEvent,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StationsScreenContent(
    state: StationsUiState,
    onEvent: (StationsUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets(0),
        topBar = { StationsTopBar(scrollBehavior = scrollBehavior) },
    ) { contentPadding ->
        AnimatedContent(
            targetState = state.list,
            contentKey = { list -> list::class },
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "stationList",
        ) { list ->
            when (list) {
                StationListUiState.Loading -> StationsLoading(contentPadding = contentPadding)

                StationListUiState.Error -> StationsError(
                    contentPadding = contentPadding,
                    onRetry = { onEvent(StationsUiEvent.Retry) },
                )

                is StationListUiState.Content -> StationList(
                    content = list,
                    contentPadding = contentPadding,
                    onEvent = onEvent,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StationsTopBar(scrollBehavior: TopAppBarScrollBehavior) {
    LargeTopAppBar(
        title = {
            Text(
                text = stringResource(Res.string.stations_title),
                style = MaterialTheme.typography.headlineLarge,
            )
        },
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StationList(
    content: StationListUiState.Content,
    contentPadding: PaddingValues,
    onEvent: (StationsUiEvent) -> Unit,
) {
    PullToRefreshBox(
        isRefreshing = content.isRefreshing,
        onRefresh = { onEvent(StationsUiEvent.Refresh) },
        modifier = Modifier.padding(top = contentPadding.calculateTopPadding()),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding() + RadioDimens.SpacingL),
        ) {
            content.sections.forEach { section ->
                item(key = "header-${section.id}", contentType = "header") {
                    SectionHeader(header = section.header, modifier = Modifier.animateItem())
                }
                items(
                    items = section.stations,
                    key = { station -> "${section.id}-${station.id}" },
                    contentType = { "station" },
                ) { station ->
                    StationRow(
                        station = station,
                        onClick = { onEvent(StationsUiEvent.StationClicked(station.id)) },
                        modifier = Modifier.animateItem(),
                    )
                }
                item(key = "expansion-${section.id}", contentType = "expansion") {
                    SectionExpansionButton(
                        expansion = section.expansion,
                        onClick = { onEvent(StationsUiEvent.SectionExpansionToggled(section.id)) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }
}
