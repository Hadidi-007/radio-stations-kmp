package hadidi.radio.stations.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

internal object RadioPalette {
    val Blue = Color(0xFF2B2CF6)
    val BlueLight = Color(0xFF8E8FFF)
    val Ink = Color(0xFF0B0B14)
    val InkElevated = Color(0xFF16162A)
    val InkHigh = Color(0xFF222238)
    val Paper = Color(0xFFF7F7FB)
    val White = Color(0xFFFFFFFF)
    val Grey = Color(0xFF6E6E80)
    val GreyLight = Color(0xFFB4B4C6)
    val LiveRed = Color(0xFFFF3B5C)
}

internal val DarkRadioColorScheme: ColorScheme = darkColorScheme(
    primary = RadioPalette.BlueLight,
    onPrimary = RadioPalette.Ink,
    primaryContainer = RadioPalette.Blue,
    onPrimaryContainer = RadioPalette.White,
    background = RadioPalette.Ink,
    onBackground = RadioPalette.White,
    surface = RadioPalette.Ink,
    onSurface = RadioPalette.White,
    surfaceVariant = RadioPalette.InkElevated,
    onSurfaceVariant = RadioPalette.GreyLight,
    surfaceContainer = RadioPalette.InkElevated,
    surfaceContainerHigh = RadioPalette.InkHigh,
    error = RadioPalette.LiveRed,
    outlineVariant = RadioPalette.InkHigh,
)

internal val LightRadioColorScheme: ColorScheme = lightColorScheme(
    primary = RadioPalette.Blue,
    onPrimary = RadioPalette.White,
    primaryContainer = RadioPalette.Blue,
    onPrimaryContainer = RadioPalette.White,
    background = RadioPalette.Paper,
    onBackground = RadioPalette.Ink,
    surface = RadioPalette.Paper,
    onSurface = RadioPalette.Ink,
    surfaceVariant = RadioPalette.White,
    onSurfaceVariant = RadioPalette.Grey,
    surfaceContainer = RadioPalette.White,
    surfaceContainerHigh = RadioPalette.White,
    error = RadioPalette.LiveRed,
    outlineVariant = Color(0xFFE4E4EE),
)
