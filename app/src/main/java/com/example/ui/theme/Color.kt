package com.example.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Centralized TOUNSIFIT ("https://tounsifit.me/") Neo-Brutalist Design Tokens.
 * Matched directly to the live site screenshots + brand palette.
 */
object TounsiFitColors {
    // Core Brand & Section Colors (from tounsifit.me screenshots)
    val CanaryYellow = Color(0xFFFFDD00)
    val CanaryYellowPressed = Color(0xFFE6C700)
    val CobaltElectric = Color(0xFF0055FF)
    val CobaltDeep = Color(0xFF003EC7)
    val TunisianRed = Color(0xFFE70013)
    val TunisianRedBright = Color(0xFFE5190A)

    // Ink, Canvas & Surface Neutrals
    val PitchBlack = Color(0xFF0A0A0A)
    val DarkSurface = Color(0xFF141414)
    val DarkSurfaceElevated = Color(0xFF1E1E1E)
    val CreamCanvas = Color(0xFFF5EFE0)
    val WarmCreamLight = Color(0xFFFAF6ED)
    val CrispWhite = Color(0xFFFFFFFF)
    val MutedGrayDark = Color(0xFF8A8A8A)
    val MutedGrayLight = Color(0xFF525252)
    val DarkHairline = Color(0xFF2B2B2B)
    val LightHairline = Color(0xFFE5DEC9)
}

// Semantic palette aliases referenced across the UI layer
val EmeraldPrimary = TounsiFitColors.CobaltElectric
val EmeraldLight = TounsiFitColors.CanaryYellow
val EmeraldDeep = TounsiFitColors.CobaltDeep
val EmeraldContainerLight = Color(0xFFE5EEFF)
val EmeraldContainerDark = Color(0xFF0B2559)

val MintTeal = TounsiFitColors.CobaltElectric
val MintContainerLight = Color(0xFFE5EEFF)
val MintContainerDark = Color(0xFF102447)

val TunisianOrange = TounsiFitColors.CanaryYellow
val AmberWarm = TounsiFitColors.CanaryYellow
val AmberContainerLight = Color(0xFFFFF5B8)
val AmberContainerDark = Color(0xFF332B00)

val CoralProtein = TounsiFitColors.TunisianRed
val CoralContainerLight = Color(0xFFFFE5E7)
val CoralContainerDark = Color(0xFF3D080D)

val WaterBlue = TounsiFitColors.CobaltElectric
val WaterWaveLight = Color(0xFF4D88FF)
val WaterWaveDeep = TounsiFitColors.CobaltDeep

val LightCanvas = TounsiFitColors.WarmCreamLight
val LightSurface = TounsiFitColors.CrispWhite
val LightSurfaceVariant = TounsiFitColors.CreamCanvas
val LightOnSurface = TounsiFitColors.PitchBlack
val LightOnSurfaceMuted = TounsiFitColors.MutedGrayLight
val LightOutline = TounsiFitColors.PitchBlack

val DarkCanvas = TounsiFitColors.PitchBlack
val DarkSurface = TounsiFitColors.DarkSurface
val DarkSurfaceVariant = TounsiFitColors.DarkSurfaceElevated
val DarkOnSurface = TounsiFitColors.CreamCanvas
val DarkOnSurfaceMuted = TounsiFitColors.MutedGrayDark
val DarkOutline = TounsiFitColors.CreamCanvas
