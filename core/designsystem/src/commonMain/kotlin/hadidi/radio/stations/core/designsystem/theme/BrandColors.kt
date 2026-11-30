package hadidi.radio.stations.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class BrandColors(val start: Color, val end: Color, val content: Color)

object BrandPalette {
    val FranceInter = BrandColors(start = Color(0xFFE2001A), end = Color(0xFF8C0012), content = Color.White)
    val Franceinfo = BrandColors(start = Color(0xFF1E1E5A), end = Color(0xFF0C0C2E), content = Color(0xFFFFD400))
    val FranceMusique = BrandColors(start = Color(0xFFC40065), end = Color(0xFF6E0039), content = Color.White)
    val FranceCulture = BrandColors(start = Color(0xFF6A1B9A), end = Color(0xFF34004F), content = Color.White)
    val Mouv = BrandColors(start = Color(0xFF00C2A8), end = Color(0xFF00695C), content = Color(0xFF0B0B14))
    val Fip = BrandColors(start = Color(0xFFE5007D), end = Color(0xFF7A0043), content = Color.White)
    val Ici = BrandColors(start = Color(0xFF0091FF), end = Color(0xFF00448A), content = Color.White)
    val Default = BrandColors(start = Color(0xFF2B2CF6), end = Color(0xFF14157A), content = Color.White)
}
