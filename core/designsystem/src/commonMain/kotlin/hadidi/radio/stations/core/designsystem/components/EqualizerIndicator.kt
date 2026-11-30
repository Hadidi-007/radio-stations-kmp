package hadidi.radio.stations.core.designsystem.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun EqualizerIndicator(color: Color, isAnimated: Boolean, modifier: Modifier = Modifier) {
    if (isAnimated) {
        AnimatedEqualizer(color = color, modifier = modifier)
    } else {
        EqualizerBars(color = color, levels = PAUSED_LEVELS, modifier = modifier)
    }
}

/** Infinite transitions keep a frame clock running: they only exist while something is on air. */
@Composable
private fun AnimatedEqualizer(color: Color, modifier: Modifier) {
    val transition = rememberInfiniteTransition(label = "equalizer")
    val levels = BAR_DURATIONS_MILLIS.mapIndexed { index, durationMillis ->
        val level by transition.animateFloat(
            initialValue = MIN_LEVEL,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = durationMillis, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "bar$index",
        )
        level
    }
    EqualizerBars(color = color, levels = levels, modifier = modifier)
}

@Composable
private fun EqualizerBars(color: Color, levels: List<Float>, modifier: Modifier) {
    Canvas(modifier = modifier.size(20.dp)) {
        val barWidth = size.width / (levels.size * 2 - 1)
        levels.forEachIndexed { index, level ->
            val barHeight = size.height * level
            drawRoundRect(
                color = color,
                topLeft = Offset(x = index * barWidth * 2, y = size.height - barHeight),
                size = Size(width = barWidth, height = barHeight),
                cornerRadius = CornerRadius(barWidth / 2),
            )
        }
    }
}

private const val MIN_LEVEL = 0.2f
private val BAR_DURATIONS_MILLIS = listOf(420, 560, 360)
private val PAUSED_LEVELS = listOf(0.45f, 0.8f, 0.3f)
