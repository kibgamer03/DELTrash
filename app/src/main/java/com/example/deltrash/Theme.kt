@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.example.deltrash

import android.content.Context
import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Фирменная палитра: первый образец вкладки «Основные цвета».
private val LightColors = lightColorScheme(
    primary = Color(0xFF3B5BA9), onPrimary = Color.White,
    primaryContainer = Color(0xFFDAE2FF), onPrimaryContainer = Color(0xFF0A2A6E),
    secondary = Color(0xFF575E71), onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE2F9), onSecondaryContainer = Color(0xFF141B2C),
    tertiary = Color(0xFF725572), tertiaryContainer = Color(0xFFFDD7FA), onTertiaryContainer = Color(0xFF2A132C),
    error = Color(0xFFBA1A1A), errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF9F9FF), surface = Color(0xFFF9F9FF),
    onBackground = Color(0xFF1A1B20), onSurface = Color(0xFF1A1B20), onSurfaceVariant = Color(0xFF44464F),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFF3F3FA),
    surfaceContainer = Color(0xFFEDEDF4), surfaceContainerHigh = Color(0xFFE8E7EF),
    surfaceContainerHighest = Color(0xFFE2E2E9),
    outline = Color(0xFF757780), outlineVariant = Color(0xFFC5C6D0)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB2C5FF), onPrimary = Color(0xFF002C71),
    primaryContainer = Color(0xFF214290), onPrimaryContainer = Color(0xFFDAE2FF),
    secondary = Color(0xFFC0C6DC), onSecondary = Color(0xFF2A3042),
    secondaryContainer = Color(0xFF404659), onSecondaryContainer = Color(0xFFDCE2F9),
    tertiary = Color(0xFFE0BBDD), tertiaryContainer = Color(0xFF593D59), onTertiaryContainer = Color(0xFFFDD7FA),
    error = Color(0xFFFFB4AB), onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF111318), surface = Color(0xFF111318),
    onBackground = Color(0xFFE2E2E9), onSurface = Color(0xFFE2E2E9), onSurfaceVariant = Color(0xFFC5C6D0),
    surfaceContainerLowest = Color(0xFF0C0E13), surfaceContainerLow = Color(0xFF1A1B20),
    surfaceContainer = Color(0xFF1E1F25), surfaceContainerHigh = Color(0xFF282A2F),
    surfaceContainerHighest = Color(0xFF33353A),
    outline = Color(0xFF8F9099), outlineVariant = Color(0xFF44464F)
)

private val AppTypography = Typography().run {
    copy(
        headlineMedium = headlineMedium.copy(fontWeight = FontWeight.SemiBold),
        headlineSmall = headlineSmall.copy(fontWeight = FontWeight.SemiBold),
        titleLarge = titleLarge.copy(fontWeight = FontWeight.SemiBold),
        titleMedium = titleMedium.copy(fontWeight = FontWeight.SemiBold),
        titleSmall = titleSmall.copy(fontWeight = FontWeight.SemiBold),
        labelLarge = labelLarge.copy(fontWeight = FontWeight.SemiBold)
    )
}

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private fun seededScheme(seed: Int, style: PaletteStyle, dark: Boolean): ColorScheme {
    val hue = hueOf(seed)
    val h1 = hue + style.primaryShift
    val h3 = hue + style.tertiaryShift
    fun t(h: Double, chroma: Double, light: Int, night: Int) = Color(tone(h, chroma, if (dark) night else light))
    fun p(light: Int, night: Int) = t(h1, style.primary, light, night)
    fun s(light: Int, night: Int) = t(hue, style.secondary, light, night)
    fun r(light: Int, night: Int) = t(h3, style.tertiary, light, night)
    fun n(light: Int, night: Int) = t(hue, style.neutral, light, night)
    fun v(light: Int, night: Int) = t(hue, style.neutral * 2, light, night)
    return (if (dark) DarkColors else LightColors).copy(
        primary = p(40, 80), onPrimary = p(100, 20), primaryContainer = p(90, 30), onPrimaryContainer = p(10, 90),
        inversePrimary = p(80, 40), surfaceTint = p(40, 80),
        secondary = s(40, 80), onSecondary = s(100, 20), secondaryContainer = s(90, 30), onSecondaryContainer = s(10, 90),
        tertiary = r(40, 80), onTertiary = r(100, 20), tertiaryContainer = r(90, 30), onTertiaryContainer = r(10, 90),
        background = n(98, 6), onBackground = n(10, 90), surface = n(98, 6), onSurface = n(10, 90),
        surfaceVariant = v(90, 30), onSurfaceVariant = v(30, 80), outline = v(50, 60), outlineVariant = v(80, 30),
        inverseSurface = n(20, 90), inverseOnSurface = n(95, 20),
        surfaceDim = n(87, 6), surfaceBright = n(98, 24),
        surfaceContainerLowest = n(100, 4), surfaceContainerLow = n(96, 10), surfaceContainer = n(94, 12),
        surfaceContainerHigh = n(92, 17), surfaceContainerHighest = n(90, 22)
    )
}

/** Палитра вкладки «Основные»; нулевой образец — фирменная палитра приложения. */
fun basicScheme(index: Int, dark: Boolean): ColorScheme =
    if (index !in 1 until basicSeeds.size) { if (dark) DarkColors else LightColors }
    else seededScheme(basicSeeds[index], PaletteStyle.TonalSpot, dark)

/** Нулевой стиль — системная палитра без изменений, остальные построены от её акцента. */
fun wallpaperScheme(context: Context, style: Int, dark: Boolean): ColorScheme {
    if (Build.VERSION.SDK_INT < 31) return basicScheme(0, dark)
    if (style !in 1 until PaletteStyle.entries.size) {
        return if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }
    return seededScheme(context.getColor(android.R.color.system_accent1_500), PaletteStyle.entries[style], dark)
}

@Composable
fun DelTrashTheme(dark: Boolean, dynamic: Boolean, style: Int, basic: Int, content: @Composable () -> Unit) {
    val context = LocalContext.current
    // Смена обоев пересоздаёт Activity, поэтому палитра вычисляется заново.
    val colors = remember(context, dark, dynamic, style, basic) {
        if (Build.VERSION.SDK_INT >= 31 && dynamic) wallpaperScheme(context, style, dark) else basicScheme(basic, dark)
    }
    MaterialExpressiveTheme(
        colorScheme = colors,
        motionScheme = MotionScheme.expressive(),
        shapes = AppShapes,
        typography = AppTypography,
        content = content
    )
}
