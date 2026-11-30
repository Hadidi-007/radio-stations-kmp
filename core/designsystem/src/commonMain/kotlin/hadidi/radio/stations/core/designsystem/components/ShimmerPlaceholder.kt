package hadidi.radio.stations.core.designsystem.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

@Composable
fun ShimmerPlaceholder(modifier: Modifier = Modifier, shape: Shape = RoundedCornerShape(8.dp)) {
    val baseColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val highlightColor = MaterialTheme.colorScheme.onSurface.copy(alpha = HIGHLIGHT_ALPHA)
    val transition = rememberInfiniteTransition(label = "shimmer")
    val offset by transition.animateFloat(
        initialValue = 0f,
        targetValue = SHIMMER_TRAVEL,
        animationSpec = infiniteRepeatable(tween(durationMillis = SHIMMER_DURATION_MILLIS, easing = LinearEasing)),
        label = "shimmerOffset",
    )
    Box(
        modifier = modifier.background(
            brush = Brush.linearGradient(
                colors = listOf(baseColor, highlightColor, baseColor),
                start = Offset(x = offset - SHIMMER_WIDTH, y = 0f),
                end = Offset(x = offset, y = 0f),
            ),
            shape = shape,
        ),
    )
}

private const val HIGHLIGHT_ALPHA = 0.08f
private const val SHIMMER_TRAVEL = 1600f
private const val SHIMMER_WIDTH = 400f
private const val SHIMMER_DURATION_MILLIS = 1200
