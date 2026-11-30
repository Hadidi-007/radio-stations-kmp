package hadidi.radio.stations.shared

import androidx.compose.ui.graphics.vector.ImageVector
import hadidi.radio.stations.core.designsystem.icons.RadioIcons
import hadidi.radio.stations.shared.resources.Res
import hadidi.radio.stations.shared.resources.tab_live
import hadidi.radio.stations.shared.resources.tab_replays
import org.jetbrains.compose.resources.StringResource

/** The live list, the screen required by the brief, is the start destination. */
internal enum class AppTab(val label: StringResource, val icon: ImageVector) {
    LIVE(Res.string.tab_live, RadioIcons.Live),
    REPLAYS(Res.string.tab_replays, RadioIcons.Replays),
}
