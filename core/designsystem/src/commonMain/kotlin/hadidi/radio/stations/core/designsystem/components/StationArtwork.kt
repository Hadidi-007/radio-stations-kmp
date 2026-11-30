package hadidi.radio.stations.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import hadidi.radio.stations.core.designsystem.theme.BrandColors
import hadidi.radio.stations.core.designsystem.theme.BrandPalette
import hadidi.radio.stations.core.designsystem.theme.RadioDimens
import hadidi.radio.stations.core.designsystem.theme.RadioTheme
import hadidi.radio.stations.core.designsystem.theme.WordmarkTextStyle

/** Brand tile standing for a station logo: the Open API does not expose any visual. */
@Composable
fun StationArtwork(
    label: String,
    colors: BrandColors,
    modifier: Modifier = Modifier,
    size: Dp = RadioDimens.ArtworkSize,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size / ARTWORK_CORNER_RATIO))
            .background(Brush.linearGradient(listOf(colors.start, colors.end)))
            // Decorative: the station or episode title is announced by the row hosting the tile.
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = colors.content,
            style = WordmarkTextStyle,
            fontSize = wordmarkFontSize(size = size, label = label),
            maxLines = 1,
            overflow = TextOverflow.Clip,
        )
    }
}

private fun wordmarkFontSize(size: Dp, label: String): TextUnit {
    val availableWidth = size.value * WORDMARK_WIDTH_RATIO
    val fittingSize = availableWidth / (label.length.coerceAtLeast(MIN_LABEL_LENGTH) * GLYPH_WIDTH_RATIO)
    return fittingSize.coerceAtMost(size.value * MAX_FONT_RATIO).sp
}

private const val ARTWORK_CORNER_RATIO = 4
private const val WORDMARK_WIDTH_RATIO = 0.8f
private const val GLYPH_WIDTH_RATIO = 0.6f
private const val MAX_FONT_RATIO = 0.32f
private const val MIN_LABEL_LENGTH = 2

@Preview
@Composable
private fun StationArtworkPreview() {
    RadioTheme {
        StationArtwork(label = "musique", colors = BrandPalette.FranceMusique)
    }
}
