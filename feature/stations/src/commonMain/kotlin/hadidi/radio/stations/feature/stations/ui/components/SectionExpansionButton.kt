package hadidi.radio.stations.feature.stations.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import hadidi.radio.stations.core.designsystem.icons.RadioIcons
import hadidi.radio.stations.core.designsystem.theme.RadioDimens
import hadidi.radio.stations.feature.stations.model.SectionExpansionUiModel
import hadidi.radio.stations.feature.stations.resources.Res
import hadidi.radio.stations.feature.stations.resources.stations_show_all
import hadidi.radio.stations.feature.stations.resources.stations_show_less
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SectionExpansionButton(
    expansion: SectionExpansionUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (label, icon) = when (expansion) {
        SectionExpansionUiModel.NotExpandable -> return

        is SectionExpansionUiModel.Collapsed ->
            stringResource(Res.string.stations_show_all, expansion.totalCount) to RadioIcons.ExpandMore

        SectionExpansionUiModel.Expanded -> stringResource(Res.string.stations_show_less) to RadioIcons.ExpandLess
    }
    TextButton(
        onClick = onClick,
        modifier = modifier.padding(horizontal = RadioDimens.SpacingS),
    ) {
        Text(text = label)
        Spacer(modifier = Modifier.width(RadioDimens.SpacingXs))
        Icon(imageVector = icon, contentDescription = null)
    }
}
