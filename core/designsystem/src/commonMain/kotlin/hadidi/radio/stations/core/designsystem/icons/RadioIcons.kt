package hadidi.radio.stations.core.designsystem.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * The handful of glyphs the app needs, drawn from Material Symbols path data. Embedding them
 * avoids shipping the whole (deprecated) material-icons-extended artifact.
 */
object RadioIcons {
    val Live: ImageVector by lazy {
        icon(
            name = "Live",
            pathData =
            "M3.24,6.15C2.51,6.43 2,7.17 2,8v12c0,1.1 0.89,2 2,2h16c1.11,0 2,-0.9 2,-2L22,8" +
                "c0,-1.11 -0.89,-2 -2,-2L8.3,6l8.26,-3.34L15.88,1 3.24,6.15zM7,20c-1.66,0 -3,-1.34 -3,-3" +
                "s1.34,-3 3,-3 3,1.34 3,3 -1.34,3 -3,3zM20,12h-2v-2h-2v2L4,12L4,8h16v4z",
        )
    }
    val Replays: ImageVector by lazy {
        icon(
            name = "Replays",
            pathData =
            "M13,3c-4.97,0 -9,4.03 -9,9L1,12l3.89,3.89 0.07,0.14L9,12L6,12c0,-3.87 3.13,-7 7,-7s7,3.13 7,7 -3.13,7 -7,7" +
                "c-1.93,0 -3.68,-0.79 -4.94,-2.06l-1.42,1.42C8.27,19.99 10.51,21 13,21c4.97,0 9,-4.03 9,-9s-4.03,-9 -9,-9zM12,8v5" +
                "l4.28,2.54 0.72,-1.21 -3.5,-2.08L13.5,8L12,8z",
        )
    }

    /** Circular arrow used by the skip buttons; mirrored horizontally for "forward". */
    val SkipBack: ImageVector by lazy {
        icon(
            name = "SkipBack",
            pathData = "M12,5V1L7,6l5,5V7c3.31,0 6,2.69 6,6s-2.69,6 -6,6 -6,-2.69 -6,-6H4c0,4.42 3.58,8 8,8s8,-3.58 8,-8 -3.58,-8 -8,-8z",
        )
    }
    val Play: ImageVector by lazy { icon(name = "Play", pathData = "M8,5v14l11,-7z") }
    val Pause: ImageVector by lazy { icon(name = "Pause", pathData = "M6,19h4V5H6v14zM14,5v14h4V5h-4z") }
    val Close: ImageVector by lazy {
        icon(
            name = "Close",
            pathData = "M19,6.41L17.59,5 12,10.59 6.41,5 5,6.41 10.59,12 5,17.59 6.41,19 12,13.41 17.59,19 19,17.59 13.41,12z",
        )
    }
    val ExpandMore: ImageVector by lazy {
        icon(
            name = "ExpandMore",
            pathData = "M16.59,8.59L12,13.17 7.41,8.59 6,10l6,6 6,-6z",
        )
    }
    val ExpandLess: ImageVector by lazy {
        icon(
            name = "ExpandLess",
            pathData = "M12,8l-6,6 1.41,1.41L12,10.83l4.59,4.58L18,14z",
        )
    }
    val SignalOff: ImageVector by lazy {
        icon(
            name = "SignalOff",
            pathData = "M11,15h2v2h-2zM11,7h2v6h-2zM11.99,2C6.47,2 2,6.48 2,12s4.47,10 9.99,10C17.52,22 22,17.52 22," +
                "12S17.52,2 11.99,2zM12,20c-4.42,0 -8,-3.58 -8,-8s3.58,-8 8,-8 8,3.58 8,8 -3.58,8 -8,8z",
        )
    }
}

private fun icon(name: String, pathData: String): ImageVector = ImageVector.Builder(
    name = name,
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
)
    .addPath(pathData = PathParser().parsePathString(pathData).toNodes(), fill = SolidColor(Color.Black))
    .build()
