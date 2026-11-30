package hadidi.radio.stations.feature.stations.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import hadidi.radio.stations.core.designsystem.components.MessageState
import hadidi.radio.stations.core.designsystem.icons.RadioIcons
import hadidi.radio.stations.feature.stations.resources.Res
import hadidi.radio.stations.feature.stations.resources.stations_error_message
import hadidi.radio.stations.feature.stations.resources.stations_error_title
import hadidi.radio.stations.feature.stations.resources.stations_retry
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun StationsError(contentPadding: PaddingValues, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    MessageState(
        icon = RadioIcons.SignalOff,
        title = stringResource(Res.string.stations_error_title),
        message = stringResource(Res.string.stations_error_message),
        actionLabel = stringResource(Res.string.stations_retry),
        onAction = onRetry,
        modifier = modifier.padding(contentPadding),
    )
}
