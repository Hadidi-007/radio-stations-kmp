package hadidi.radio.stations.feature.stations.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import hadidi.radio.stations.core.designsystem.components.ListItemPlaceholder
import hadidi.radio.stations.core.designsystem.components.ShimmerPlaceholder
import hadidi.radio.stations.core.designsystem.theme.RadioDimens

@Composable
internal fun StationsLoading(contentPadding: PaddingValues, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.clearAndSetSemantics { },
        contentPadding = contentPadding,
        userScrollEnabled = false,
    ) {
        item {
            ShimmerPlaceholder(
                modifier = Modifier
                    .padding(start = RadioDimens.SpacingL, top = RadioDimens.SpacingXl, bottom = RadioDimens.SpacingM)
                    .size(width = 140.dp, height = 28.dp),
            )
        }
        items(PLACEHOLDER_COUNT) { ListItemPlaceholder() }
    }
}

private const val PLACEHOLDER_COUNT = 8
