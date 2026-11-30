package hadidi.radio.stations.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import hadidi.radio.stations.core.designsystem.theme.RadioDimens

@Composable
fun ListItemPlaceholder(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = RadioDimens.SpacingL, vertical = RadioDimens.SpacingS),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RadioDimens.SpacingM),
    ) {
        ShimmerPlaceholder(modifier = Modifier.size(RadioDimens.ArtworkSize), shape = RoundedCornerShape(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(RadioDimens.SpacingS)) {
            ShimmerPlaceholder(modifier = Modifier.fillMaxWidth(0.5f).height(16.dp))
            ShimmerPlaceholder(modifier = Modifier.fillMaxWidth(0.8f).height(12.dp))
        }
    }
}
