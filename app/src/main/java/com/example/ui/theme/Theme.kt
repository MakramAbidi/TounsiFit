package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class TounsiBrutalistTokens(
    val isDark: Boolean,
    val canvas: Color,
    val cardSurface: Color,
    val cardSurfaceAlt: Color,
    val inkPrimary: Color,
    val inkMuted: Color,
    val border: Color,
    val hardShadow: Color,
    val redShadow: Color,
    val yellowAccent: Color,
    val onYellowAccent: Color,
    val cobaltAccent: Color,
    val onCobaltAccent: Color,
    val redAccent: Color,
    val onRedAccent: Color,
    val marqueeBg: Color,
    val marqueeText: Color,
    val marqueeStar: Color,
    val borderWidth: Dp = 1.25.dp,
    val shadowOffset: Dp = 2.dp,
    val cardRadius: Dp = 18.dp,
    val buttonRadius: Dp = 14.dp,
    val pillRadius: Dp = 999.dp
)

private val LightBrutalistTokens = TounsiBrutalistTokens(
    isDark = false,
    canvas = TounsiFitColors.WarmCreamLight,
    cardSurface = TounsiFitColors.CrispWhite,
    cardSurfaceAlt = TounsiFitColors.CreamCanvas,
    inkPrimary = TounsiFitColors.PitchBlack,
    inkMuted = TounsiFitColors.MutedGrayLight,
    border = TounsiFitColors.PitchBlack,
    hardShadow = TounsiFitColors.PitchBlack,
    redShadow = TounsiFitColors.TunisianRed,
    yellowAccent = TounsiFitColors.CanaryYellow,
    onYellowAccent = TounsiFitColors.PitchBlack,
    cobaltAccent = TounsiFitColors.CobaltElectric,
    onCobaltAccent = TounsiFitColors.CrispWhite,
    redAccent = TounsiFitColors.TunisianRed,
    onRedAccent = TounsiFitColors.CrispWhite,
    marqueeBg = TounsiFitColors.PitchBlack,
    marqueeText = TounsiFitColors.CanaryYellow,
    marqueeStar = TounsiFitColors.TunisianRed
)

private val DarkBrutalistTokens = TounsiBrutalistTokens(
    isDark = true,
    canvas = TounsiFitColors.PitchBlack,
    cardSurface = TounsiFitColors.DarkSurface,
    cardSurfaceAlt = TounsiFitColors.DarkSurfaceElevated,
    inkPrimary = TounsiFitColors.CreamCanvas,
    inkMuted = TounsiFitColors.MutedGrayDark,
    border = TounsiFitColors.CreamCanvas,
    hardShadow = TounsiFitColors.TunisianRed,
    redShadow = TounsiFitColors.CanaryYellow,
    yellowAccent = TounsiFitColors.CanaryYellow,
    onYellowAccent = TounsiFitColors.PitchBlack,
    cobaltAccent = TounsiFitColors.CobaltElectric,
    onCobaltAccent = TounsiFitColors.CrispWhite,
    redAccent = TounsiFitColors.TunisianRed,
    onRedAccent = TounsiFitColors.CrispWhite,
    marqueeBg = TounsiFitColors.CanaryYellow,
    marqueeText = TounsiFitColors.PitchBlack,
    marqueeStar = TounsiFitColors.TunisianRed
)

val LocalTounsiBrutalistColors = staticCompositionLocalOf { LightBrutalistTokens }

private val TounsiLightColorScheme = lightColorScheme(
    primary = TounsiFitColors.PitchBlack,
    onPrimary = TounsiFitColors.CanaryYellow,
    primaryContainer = TounsiFitColors.CanaryYellow,
    onPrimaryContainer = TounsiFitColors.PitchBlack,
    secondary = TounsiFitColors.CobaltElectric,
    onSecondary = TounsiFitColors.CrispWhite,
    secondaryContainer = Color(0xFFE5EEFF),
    onSecondaryContainer = TounsiFitColors.CobaltDeep,
    tertiary = TounsiFitColors.TunisianRed,
    onTertiary = TounsiFitColors.CrispWhite,
    tertiaryContainer = Color(0xFFFFE5E7),
    onTertiaryContainer = Color(0xFF7A000A),
    error = TounsiFitColors.TunisianRed,
    onError = TounsiFitColors.CrispWhite,
    errorContainer = Color(0xFFFFE5E7),
    onErrorContainer = Color(0xFF7A000A),
    background = TounsiFitColors.WarmCreamLight,
    onBackground = TounsiFitColors.PitchBlack,
    surface = TounsiFitColors.CrispWhite,
    onSurface = TounsiFitColors.PitchBlack,
    surfaceVariant = TounsiFitColors.CreamCanvas,
    onSurfaceVariant = TounsiFitColors.MutedGrayLight,
    outline = TounsiFitColors.PitchBlack,
    outlineVariant = TounsiFitColors.LightHairline
)

private val TounsiDarkColorScheme = darkColorScheme(
    primary = TounsiFitColors.CanaryYellow,
    onPrimary = TounsiFitColors.PitchBlack,
    primaryContainer = Color(0xFF332B00),
    onPrimaryContainer = TounsiFitColors.CanaryYellow,
    secondary = TounsiFitColors.CobaltElectric,
    onSecondary = TounsiFitColors.CrispWhite,
    secondaryContainer = Color(0xFF0A245E),
    onSecondaryContainer = Color(0xFFD6E4FF),
    tertiary = TounsiFitColors.TunisianRed,
    onTertiary = TounsiFitColors.CrispWhite,
    tertiaryContainer = Color(0xFF3D080D),
    onTertiaryContainer = Color(0xFFFFD6D9),
    error = TounsiFitColors.TunisianRed,
    onError = TounsiFitColors.CrispWhite,
    errorContainer = Color(0xFF3D080D),
    onErrorContainer = Color(0xFFFFD6D9),
    background = TounsiFitColors.PitchBlack,
    onBackground = TounsiFitColors.CreamCanvas,
    surface = TounsiFitColors.DarkSurface,
    onSurface = TounsiFitColors.CreamCanvas,
    surfaceVariant = TounsiFitColors.DarkSurfaceElevated,
    onSurfaceVariant = TounsiFitColors.MutedGrayDark,
    outline = TounsiFitColors.CreamCanvas,
    outlineVariant = TounsiFitColors.DarkHairline
)

val TounsiFitShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TounsiFitTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) TounsiDarkColorScheme else TounsiLightColorScheme
    val brutalistTokens = if (darkTheme) DarkBrutalistTokens else LightBrutalistTokens
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalTounsiBrutalistColors provides brutalistTokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TounsiFitTypography,
            shapes = TounsiFitShapes,
            content = content
        )
    }
}
