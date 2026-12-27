package app.namaztakip.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
    surfaceContainer = Color.White, surfaceContainerHigh = Color.White, surfaceContainerHighest = Color.White,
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
    surfaceContainer = Color(0xFF15211C), surfaceContainerHigh = Color(0xFF17241F), surfaceContainerHighest = Color(0xFF17241F),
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

/** Kullanıcının seçebildiği renk temaları. */
enum class AppTheme(
    val label: String,
    val primary: Long, val primaryDark: Long,
    val container: Long, val containerDark: Long,
    val background: Long, val backgroundDark: Long,
    val accent: Long,
    /** null: vakte göre gökyüzü */
    val hero: List<Long>?,
) {
    ZUMRUT("Zümrüt", 0xFF0F5C45, 0xFF63CFA2, 0xFFDCEFE6, 0xFF1B3F33, 0xFFF6F4EF, 0xFF0B1310, 0xFFA8812A, null),
    SAFAK("Şafak", 0xFF6B3E8F, 0xFFD3AFF2, 0xFFEEE2F7, 0xFF3A2650, 0xFFF8F4F9, 0xFF120D18, 0xFFE07A3F,
        listOf(0xFF1B1446, 0xFF5A2A6E, 0xFFE07D4F)),
    GECE("Gece", 0xFF23408E, 0xFFA9C2FF, 0xFFDDE5F8, 0xFF1F2D52, 0xFFF3F5FA, 0xFF0A0F1C, 0xFFC9A24A,
        listOf(0xFF060B1E, 0xFF13224A, 0xFF2E4A86)),
    KUM("Çöl", 0xFF8A5A1E, 0xFFF0C27E, 0xFFF4E6D0, 0xFF46331A, 0xFFFAF6EF, 0xFF15100A, 0xFF0F5C45,
        listOf(0xFF5B3A17, 0xFFA8702E, 0xFFE3B36B)),
    GUL("Gül", 0xFF9C3D5A, 0xFFF4AFC4, 0xFFF7E1E8, 0xFF4E2232, 0xFFFBF5F6, 0xFF170D11, 0xFFB8860B,
        listOf(0xFF4A1A2C, 0xFF8E3E5C, 0xFFD98BA0)),
    OKYANUS("Okyanus", 0xFF0E6E78, 0xFF7FD8DF, 0xFFD6F0F1, 0xFF15414A, 0xFFF2F8F8, 0xFF081314, 0xFFC9A24A,
        listOf(0xFF052A33, 0xFF0E6E78, 0xFF4DB3B8)),
    KABE("Kâbe", 0xFF1E1E1E, 0xFFE8C46A, 0xFFEDE6D6, 0xFF2E2919, 0xFFF7F4EC, 0xFF0B0A08, 0xFFB8892B,
        listOf(0xFF050505, 0xFF1F1A10, 0xFF6B5320)),
    MEDINE("Medine", 0xFF1F7A3E, 0xFF7FDB9A, 0xFFDDF1E2, 0xFF1A4227, 0xFFF4F8F3, 0xFF09130C, 0xFFB8892B,
        listOf(0xFF0C3A1E, 0xFF1F7A3E, 0xFF8FC98A)),
    IZNIK("İznik", 0xFF1D4F9C, 0xFF9DBEFF, 0xFFDCE6F7, 0xFF1C3156, 0xFFF4F7FB, 0xFF090E18, 0xFF0F9C9A,
        listOf(0xFF0B2559, 0xFF1D4F9C, 0xFF31A9B8)),
    LALE("Lale", 0xFFA8243A, 0xFFFFA3AE, 0xFFF8DFE2, 0xFF55202A, 0xFFFCF5F5, 0xFF170A0C, 0xFF2E7D4F,
        listOf(0xFF3D0A14, 0xFFA8243A, 0xFFE8707C)),
    ERGUVAN("Erguvan", 0xFF8A2F8A, 0xFFF0A8F0, 0xFFF4E0F4, 0xFF46204A, 0xFFFAF4FA, 0xFF150B15, 0xFFD9A030,
        listOf(0xFF2E0E3A, 0xFF8A2F8A, 0xFFD27BC4)),
    SEHER("Seher", 0xFF3D5A98, 0xFFB5C8FF, 0xFFE2E8F8, 0xFF263559, 0xFFF6F6FB, 0xFF0B0E17, 0xFFE08A9C,
        listOf(0xFF1A2550, 0xFF6A6FB0, 0xFFF0A9A0)),
    TOPRAK("Toprak", 0xFF9A4A26, 0xFFF5AF8A, 0xFFF6E3D8, 0xFF4E2817, 0xFFFBF6F2, 0xFF160D08, 0xFF2F6B5E,
        listOf(0xFF3E1A0C, 0xFF9A4A26, 0xFFD99062)),
    GRAFIT("Grafit", 0xFF3A4450, 0xFFC3CCD8, 0xFFE3E7EC, 0xFF2A313A, 0xFFF5F6F8, 0xFF0D0F12, 0xFF2F9E8F,
        listOf(0xFF14181D, 0xFF2E3742, 0xFF5D6B7A)),
}

/** Vurgu rengi: düğmeler, halkalar, rozetler ve seçili sekmelerde kullanılan ikinci renk. */
enum class Accent(val label: String, val light: Long, val dark: Long) {
    TEMA("Temaya göre", 0, 0),
    ALTIN("Altın", 0xFFB8892B, 0xFFF2C45A),
    TURKUAZ("Turkuaz", 0xFF0F8B8D, 0xFF5FD4D6),
    MERCAN("Mercan", 0xFFD9573B, 0xFFFF9A7F),
    LAVANTA("Lavanta", 0xFF7B5CC4, 0xFFC5B0FF),
    GUL("Gül", 0xFFC2416B, 0xFFFF9CBB),
    GOKYUZU("Gökyüzü", 0xFF2F7FD0, 0xFF8FC4FF),
    ZEYTIN("Zeytin", 0xFF6B8E23, 0xFFB9DA74),
    TURUNCU("Turuncu", 0xFFE07A1F, 0xFFFFB46B),
}

enum class ThemeMode(val label: String) { SYSTEM("Sistem"), LIGHT("Açık"), DARK("Koyu") }

object ThemeStore {
    val theme = kotlinx.coroutines.flow.MutableStateFlow(AppTheme.ZUMRUT)
    val mode = kotlinx.coroutines.flow.MutableStateFlow(ThemeMode.SYSTEM)
    val accent = kotlinx.coroutines.flow.MutableStateFlow(Accent.TEMA)
    /** Büyük yazı modu: uygulama içi yazı ölçeği (telefonun kendi ayarının üstüne eklenir). */
    val fontScale = kotlinx.coroutines.flow.MutableStateFlow(1f)
    /** Sade ana ekran: ek kartları gizler. */
    val simpleHome = kotlinx.coroutines.flow.MutableStateFlow(false)
    fun setFontScale(c: android.content.Context, v: Float) {
        fontScale.value = v
        c.getSharedPreferences("theme", android.content.Context.MODE_PRIVATE).edit().putFloat("font_scale", v).apply()
    }
    fun setSimpleHome(c: android.content.Context, v: Boolean) {
        simpleHome.value = v
        c.getSharedPreferences("theme", android.content.Context.MODE_PRIVATE).edit().putBoolean("simple_home", v).apply()
    }
    fun load(c: android.content.Context) {
        val p = c.getSharedPreferences("theme", android.content.Context.MODE_PRIVATE)
        fontScale.value = p.getFloat("font_scale", 1f)
        simpleHome.value = p.getBoolean("simple_home", false)
        accent.value = Accent.entries.firstOrNull { it.name == p.getString("accent", null) } ?: Accent.TEMA
        theme.value = AppTheme.entries.firstOrNull { it.name == p.getString("theme", null) } ?: AppTheme.ZUMRUT
        mode.value = ThemeMode.entries.firstOrNull { it.name == p.getString("mode", null) } ?: ThemeMode.SYSTEM
    }
    fun set(c: android.content.Context, t: AppTheme? = null, m: ThemeMode? = null, a: Accent? = null) {
        t?.let { theme.value = it }; m?.let { mode.value = it }; a?.let { accent.value = it }
        c.getSharedPreferences("theme", android.content.Context.MODE_PRIVATE).edit()
            .putString("theme", theme.value.name).putString("mode", mode.value.name)
            .putString("accent", accent.value.name).apply()
    }
}

private fun schemeFor(t: AppTheme, dark: Boolean) = if (t == AppTheme.ZUMRUT) { if (dark) Dark else Light } else if (!dark) Light.copy(
    primary = Color(t.primary), primaryContainer = Color(t.container),
    onPrimaryContainer = Color(t.primary).copy(alpha = 1f).let { lerpColor(it, Color.Black, 0.55f) },
    secondary = Color(t.accent), tertiary = Color(t.accent),
    background = Color(t.background), surface = Color(t.background),
) else Dark.copy(
    primary = Color(t.primaryDark), onPrimary = lerpColor(Color(t.primary), Color.Black, 0.6f),
    primaryContainer = Color(t.containerDark), onPrimaryContainer = lerpColor(Color(t.primaryDark), Color.White, 0.6f),
    background = Color(t.backgroundDark), surface = Color(t.backgroundDark),
    surfaceContainerLowest = lerpColor(Color(t.backgroundDark), Color.Black, 0.3f),
    surfaceContainerLow = lerpColor(Color(t.backgroundDark), Color(t.containerDark), 0.25f),
    surfaceContainer = lerpColor(Color(t.backgroundDark), Color(t.containerDark), 0.4f),
    surfaceContainerHigh = lerpColor(Color(t.backgroundDark), Color(t.containerDark), 0.5f),
    surfaceContainerHighest = lerpColor(Color(t.backgroundDark), Color(t.containerDark), 0.5f),
)

private fun lerpColor(a: Color, b: Color, f: Float) = androidx.compose.ui.graphics.lerp(a, b, f)

/** Seçili vurgu rengi (açık/koyu moda göre) ve koyu zeminde okunan açık tonu. */
val LocalAccent = androidx.compose.runtime.staticCompositionLocalOf { Color(0xFFB8892B) }
val LocalAccentOnDark = androidx.compose.runtime.staticCompositionLocalOf { Color(0xFFF3DDA0) }

private fun accentFor(t: AppTheme, a: Accent, dark: Boolean): Color = when {
    a != Accent.TEMA -> Color(if (dark) a.dark else a.light)
    dark -> lerpColor(Color(t.accent), Color.White, 0.35f)
    else -> Color(t.accent)
}

/** Ana sayfa başlık rengi: temanın kendi geçişi ya da vakte göre gökyüzü. */
val LocalHero = androidx.compose.runtime.staticCompositionLocalOf<List<Long>?> { null }

@Composable
fun isAppDark(): Boolean {
    val mode by ThemeStore.mode.collectAsState()
    return when (mode) { ThemeMode.SYSTEM -> isSystemInDarkTheme(); ThemeMode.LIGHT -> false; ThemeMode.DARK -> true }
}

@Composable
fun SalahlyTheme(content: @Composable () -> Unit) {
    val t by ThemeStore.theme.collectAsState()
    val a by ThemeStore.accent.collectAsState()
    val dark = isAppDark()
    val accent = accentFor(t, a, dark)
    val onDarkAccent = if (a == Accent.TEMA) (if (t == AppTheme.ZUMRUT) Brand.GoldLight else lerpColor(Color(t.accent), Color.White, 0.55f))
        else lerpColor(Color(a.dark), Color.White, 0.25f)
    val scheme = schemeFor(t, dark).let { sc ->
        sc.copy(
            secondary = accent, tertiary = accent,
            secondaryContainer = lerpColor(accent, sc.background, if (dark) 0.75f else 0.82f),
            onSecondaryContainer = if (dark) lerpColor(accent, Color.White, 0.6f) else lerpColor(accent, Color.Black, 0.6f),
            tertiaryContainer = lerpColor(accent, sc.background, if (dark) 0.75f else 0.82f),
            onTertiaryContainer = if (dark) lerpColor(accent, Color.White, 0.6f) else lerpColor(accent, Color.Black, 0.6f),
            onSecondary = Color.White, onTertiary = Color.White,
        )
    }
    androidx.compose.runtime.CompositionLocalProvider(
        LocalHero provides t.hero, LocalAccent provides accent, LocalAccentOnDark provides onDarkAccent,
    ) {
        val fs by ThemeStore.fontScale.collectAsState()
        val d = androidx.compose.ui.platform.LocalDensity.current
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(d.density, d.fontScale * fs),
        ) {
            MaterialTheme(
                colorScheme = scheme,
                typography = AppTypography,
                content = content,
            )
        }
    }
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
