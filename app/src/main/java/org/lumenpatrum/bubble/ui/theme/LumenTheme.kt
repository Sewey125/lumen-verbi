package org.lumenpatrum.bubble.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.lumenpatrum.bubble.data.ThemeMode

@Immutable
data class LumenColors(
    val isDark: Boolean,
    val background: Color,
    val backgroundDeep: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val cardBorder: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val mutedText: Color,
    val gold: Color,
    val goldSoft: Color,
    val crimson: Color,
    val indigo: Color,
    val pearlTop: Color,
    val pearlMid: Color,
    val pearlEdge: Color,
    val haloGlow: Color,
    val depthTints: List<Color>
)

private val LightLumenColors = LumenColors(
    isDark = false,
    background = Color(0xFFFBF7EE),
    backgroundDeep = Color(0xFFF1E8D5),
    surface = Color(0xFFFFFDF8),
    surfaceElevated = Color(0xFFF7F0E2),
    cardBorder = Color(0xFFE3D5BA),
    primaryText = Color(0xFF1D273B),
    secondaryText = Color(0xFF4A5366),
    mutedText = Color(0xFF7A7D86),
    gold = Color(0xFFAF8032),
    goldSoft = Color(0x28C69749),
    crimson = Color(0xFF7E323C),
    indigo = Color(0xFF283A5E),
    pearlTop = Color(0xFFFFFFFF),
    pearlMid = Color(0xFFF5EBD5),
    pearlEdge = Color(0xFFD2BA91),
    haloGlow = Color(0x66D9B266),
    depthTints = listOf(
        Color(0xFFFFFDF9), // Layer 1 - pure pearl light
        Color(0xFFF9F3E6), // Layer 2 - warm parchment
        Color(0xFFF4EBDA), // Layer 3 - deeper manuscript
        Color(0xFFEFE4D0), // Layer 4 - quiet candlelit cloister
        Color(0xFFE8DAC0)  // Layer 5 - deep wellspring gold-parchment
    )
)

private val DarkLumenColors = LumenColors(
    isDark = true,
    background = Color(0xFF0E1320),
    backgroundDeep = Color(0xFF070A12),
    surface = Color(0xFF161E31),
    surfaceElevated = Color(0xFF1E2840),
    cardBorder = Color(0xFF2E3A55),
    primaryText = Color(0xFFF3EFE6),
    secondaryText = Color(0xFFC5CBE0),
    mutedText = Color(0xFF8C96B0),
    gold = Color(0xFFDFB56A),
    goldSoft = Color(0x26DFB56A),
    crimson = Color(0xFFC96E78),
    indigo = Color(0xFF536EA6),
    pearlTop = Color(0xFFFDFBF4),
    pearlMid = Color(0xFFEADCC1),
    pearlEdge = Color(0xFF9F8865),
    haloGlow = Color(0x55DFB56A),
    depthTints = listOf(
        Color(0xFF1B243A), // Layer 1 - moonlit pearl sanctuary
        Color(0xFF161E32), // Layer 2 - chapel dusk
        Color(0xFF131A2B), // Layer 3 - deeper scriptorium
        Color(0xFF101624), // Layer 4 - nocturnal prayer vigil
        Color(0xFF0B101C)  // Layer 5 - deep wellspring night
    )
)

val LocalLumenColors = staticCompositionLocalOf { LightLumenColors }

private val LumenTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.2).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 30.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.2.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        lineHeight = 27.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.5.sp,
        lineHeight = 22.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.7.sp
    )
)

val QuoteItalicStyle = TextStyle(
    fontFamily = FontFamily.Serif,
    fontStyle = FontStyle.Italic
)

@Composable
fun LumenPatrumTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val lumen = if (useDark) DarkLumenColors else LightLumenColors

    val colorScheme = if (useDark) {
        darkColorScheme(
            primary = lumen.gold,
            onPrimary = Color(0xFF141923),
            secondary = lumen.indigo,
            onSecondary = lumen.primaryText,
            background = lumen.background,
            onBackground = lumen.primaryText,
            surface = lumen.surface,
            onSurface = lumen.primaryText,
            surfaceVariant = lumen.surfaceElevated,
            onSurfaceVariant = lumen.secondaryText,
            outline = lumen.cardBorder
        )
    } else {
        lightColorScheme(
            primary = lumen.gold,
            onPrimary = Color(0xFFFFFCF5),
            secondary = lumen.indigo,
            onSecondary = Color(0xFFFFFFFF),
            background = lumen.background,
            onBackground = lumen.primaryText,
            surface = lumen.surface,
            onSurface = lumen.primaryText,
            surfaceVariant = lumen.surfaceElevated,
            onSurfaceVariant = lumen.secondaryText,
            outline = lumen.cardBorder
        )
    }

    CompositionLocalProvider(LocalLumenColors provides lumen) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LumenTypography,
            content = content
        )
    }
}
