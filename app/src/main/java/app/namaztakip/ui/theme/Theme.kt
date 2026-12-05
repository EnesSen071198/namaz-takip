package app.namaztakip.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import app.namaztakip.R
import app.namaztakip.data.Vakit

/** Salahly marka renkleri: zümrüt yeşili + altın, sıcak fildişi zemin. */
object Brand {
    val Emerald = Color(0xFF0F5C45)
    val EmeraldDeep = Color(0xFF083A2C)
    val Gold = Color(0xFFC9A24A)
    val GoldLight = Color(0xFFF3DDA0)
    val Ivory = Color(0xFFF6F4EF)
}

private val Light = lightColorScheme(
    primary = Brand.Emerald, onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEFE6), onPrimaryContainer = Color(0xFF07382A),
    secondary = Color(0xFFA8812A), onSecondary = Color.White,
    secondaryContainer = Color(0xFFF6EBCF), onSecondaryContainer = Color(0xFF3D2E07),
    tertiary = Color(0xFFA8812A), tertiaryContainer = Color(0xFFF6EBCF), onTertiaryContainer = Color(0xFF3D2E07),
    background = Brand.Ivory, onBackground = Color(0xFF17201C),
    surface = Brand.Ivory, onSurface = Color(0xFF17201C),
    surfaceVariant = Color(0xFFEDEAE3), onSurfaceVariant = Color(0xFF5C6761),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFFBFAF7),
    surfaceContainer = Color.White, surfaceContainerHigh = Color(0xFFF1EFE9), surfaceContainerHighest = Color(0xFFEAE7E0),
    outline = Color(0xFFCFCBC1), outlineVariant = Color(0xFFE6E2D9),
    error = Color(0xFFB3261E), errorContainer = Color(0xFFFBE3DF), onErrorContainer = Color(0xFF5C1410),
)

private val Dark = darkColorScheme(
    primary = Color(0xFF63CFA2), onPrimary = Color(0xFF003826),
    primaryContainer = Color(0xFF1B3F33), onPrimaryContainer = Color(0xFFC3EEDB),
    secondary = Color(0xFFE5C579), onSecondary = Color(0xFF3D2E07),
    secondaryContainer = Color(0xFF3A301A), onSecondaryContainer = Color(0xFFF6E3B4),
    tertiary = Color(0xFFE5C579), tertiaryContainer = Color(0xFF3A301A), onTertiaryContainer = Color(0xFFF6E3B4),
    background = Color(0xFF0B1310), onBackground = Color(0xFFE6ECE9),
    surface = Color(0xFF0B1310), onSurface = Color(0xFFE6ECE9),
    surfaceVariant = Color(0xFF1C2823), onSurfaceVariant = Color(0xFFA2B0A9),
    surfaceContainerLowest = Color(0xFF08100D), surfaceContainerLow = Color(0xFF111B17),
    surfaceContainer = Color(0xFF15211C), surfaceContainerHigh = Color(0xFF1C2924), surfaceContainerHighest = Color(0xFF24322C),
    outline = Color(0xFF34443D), outlineVariant = Color(0xFF26332E),
    errorContainer = Color(0xFF4A1A17), onErrorContainer = Color(0xFFFFDAD5),
)

private val base = Typography()
private val AppTypography = Typography(
    displayLarge = base.displayLarge.copy(fontWeight = FontWeight.Light, letterSpacing = (-1).sp),
    headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp),
    headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp),
    headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.Medium),
    labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.2.sp),
    labelMedium = base.labelMedium.copy(letterSpacing = 0.4.sp),
)

/** Rakamlar için: sabit genişlikli, ince, geniş. */
val CountdownStyle = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.Light,
    fontSize = 58.sp,
    letterSpacing = (-1).sp,
    fontFeatureSettings = "tnum",
)

@Composable
fun SalahlyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) Dark else Light,
        typography = AppTypography,
        content = content,
    )
}

/** Günün saatine göre kahraman alanı gökyüzü renkleri. */
fun skyFor(current: Vakit?): Brush = Brush.verticalGradient(
    when (current) {
        Vakit.IMSAK -> listOf(Color(0xFF1C2452), Color(0xFF5B3F86), Color(0xFFD9876A))
        Vakit.GUNES -> listOf(Color(0xFF1D5F8F), Color(0xFF3E8DBA), Color(0xFF8CC3DA))
        Vakit.OGLE -> listOf(Color(0xFF0E5A86), Color(0xFF2A86B3), Color(0xFF63B2CF))
        Vakit.IKINDI -> listOf(Color(0xFF2B4E7A), Color(0xFFB0673A), Color(0xFFE5A35C))
        Vakit.AKSAM -> listOf(Color(0xFF241A45), Color(0xFF7C3A63), Color(0xFFD06A55))
        Vakit.YATSI, null -> listOf(Color(0xFF060B1E), Color(0xFF101C3F), Color(0xFF1D3160))
    }
)

fun Vakit.icon(): Int = when (this) {
    Vakit.IMSAK -> R.drawable.ic_v_imsak
    Vakit.GUNES -> R.drawable.ic_v_gunes
    Vakit.OGLE -> R.drawable.ic_v_ogle
    Vakit.IKINDI -> R.drawable.ic_v_ikindi
    Vakit.AKSAM -> R.drawable.ic_v_aksam
    Vakit.YATSI -> R.drawable.ic_v_yatsi
}

/** Liste satırlarında her vaktin kendi aksan rengi. */
fun Vakit.tint(): Color = when (this) {
    Vakit.IMSAK -> Color(0xFF5B5FC7)
    Vakit.GUNES -> Color(0xFFE08A2C)
    Vakit.OGLE -> Color(0xFF2F8FC0)
    Vakit.IKINDI -> Color(0xFFC77A2E)
    Vakit.AKSAM -> Color(0xFFC2546A)
    Vakit.YATSI -> Color(0xFF34477E)
}
