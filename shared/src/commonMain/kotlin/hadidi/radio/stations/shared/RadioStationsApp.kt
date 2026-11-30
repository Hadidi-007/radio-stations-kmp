package hadidi.radio.stations.shared

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import hadidi.radio.stations.core.designsystem.theme.RadioTheme
import hadidi.radio.stations.feature.player.ui.PlayerBar
import hadidi.radio.stations.feature.replays.ui.ReplaysScreen
import hadidi.radio.stations.feature.stations.ui.StationsScreen
import org.jetbrains.compose.resources.stringResource
import kotlin.experimental.ExperimentalObjCRefinement
import kotlin.native.HiddenFromObjC

/**
 * Two flat tabs and no back stack: a navigation library would bring nothing yet. Each tab keeps its
 * own saved state (scroll position…) through a [rememberSaveableStateHolder]; the player is shared.
 * Back from a secondary tab returns to the start tab (LIVE), as recommended for bottom navigation.
 */
@OptIn(ExperimentalComposeUiApi::class, ExperimentalObjCRefinement::class)
@HiddenFromObjC // iOS hosts it through MainViewController.
@Composable
fun RadioStationsApp() {
    RadioTheme {
        var selectedTab by rememberSaveable { mutableStateOf(AppTab.LIVE) }
        @Suppress("DEPRECATION") // NavigationBackHandler would need an extra navigation-event artifact for one handler.
        BackHandler(enabled = selectedTab != AppTab.LIVE) { selectedTab = AppTab.LIVE }
        val tabStates = rememberSaveableStateHolder()
        Scaffold(
            contentWindowInsets = WindowInsets(0),
            bottomBar = {
                Column {
                    PlayerBar()
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                        AppTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = tab == selectedTab,
                                onClick = { selectedTab = tab },
                                icon = { Icon(imageVector = tab.icon, contentDescription = null) },
                                label = { Text(text = stringResource(tab.label)) },
                            )
                        }
                    }
                }
            },
        ) { contentPadding ->
            Box(modifier = Modifier.padding(contentPadding).consumeWindowInsets(contentPadding)) {
                tabStates.SaveableStateProvider(key = selectedTab.name) {
                    when (selectedTab) {
                        AppTab.LIVE -> StationsScreen()
                        AppTab.REPLAYS -> ReplaysScreen()
                    }
                }
            }
        }
    }
}
