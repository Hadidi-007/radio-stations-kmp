package hadidi.radio.stations.feature.stations.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import hadidi.radio.stations.core.designsystem.theme.RadioDimens
import hadidi.radio.stations.feature.stations.model.SectionHeaderUiModel
import hadidi.radio.stations.feature.stations.resources.Res
import hadidi.radio.stations.feature.stations.resources.stations_section_live
import hadidi.radio.stations.feature.stations.resources.stations_section_local_radios
import hadidi.radio.stations.feature.stations.resources.stations_section_web_radios
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SectionHeader(header: SectionHeaderUiModel, modifier: Modifier = Modifier) {
    val (overline, title) = when (header) {
        SectionHeaderUiModel.Live -> null to stringResource(Res.string.stations_section_live)

        is SectionHeaderUiModel.WebRadios -> stringResource(Res.string.stations_section_web_radios) to header.brandTitle

        is SectionHeaderUiModel.LocalRadios -> stringResource(
            Res.string.stations_section_local_radios,
        ) to header.brandTitle
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { heading() }
            .padding(
                start = RadioDimens.SpacingL,
                end = RadioDimens.SpacingL,
                top = RadioDimens.SpacingXl,
                bottom = RadioDimens.SpacingS,
            ),
    ) {
        overline?.let { text ->
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}
