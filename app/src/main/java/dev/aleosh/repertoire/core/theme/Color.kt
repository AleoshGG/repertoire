package dev.aleosh.repertoire.core.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// -----------------------------------------------------------------------------
// Brand & Accent Colors (Primary brand #FF174F preserved)
// -----------------------------------------------------------------------------
val RepertoirePink = Color(0xFFFF174F)
val RepertoirePinkLightMode = Color(0xFFD90429)
val RepertoireOnPink = Color(0xFFFFFFFF)
val RepertoireSelected = Color(0xFF2C131C)
val RepertoireSelectedLight = Color(0xFFFDE8EE)
val RepertoireIconBadgeBg = Color(0xFF22141B)
val RepertoireIconBadgeBgLight = Color(0xFFFDE8EE)
val RepertoireChorusSurface = Color(0xFF1D131A)
val RepertoireChorusSurfaceLight = Color(0xFFFFF5F7)

// -----------------------------------------------------------------------------
// Ambient Nocturnal Background & Glow Orbs (Figma 01 Standard)
// -----------------------------------------------------------------------------
val RepertoireBackground = Color(0xFF0E0E13)
val RepertoirePresentationDarkBg = Color(0xFF101014)
val RepertoireGlowCrimson = Color(0xFFFF2D55)
val RepertoireGlowWarm = Color(0xFFFF6B8A)
val RepertoireGlowViolet = Color(0xFF7C3AED)

// -----------------------------------------------------------------------------
// Dark Surfaces, Borders & Text (Figma 01 Standard)
// -----------------------------------------------------------------------------
val RepertoireSurfaceLowest = Color(0xFF0A0A0E)
val RepertoireSurface = Color(0xFF14131A)
val RepertoireCardSurface = Color(0xEB14131A) // #14131A @ 92%
val RepertoireInputSurface = Color(0xFF1B1A23)
val RepertoireSegmentTrackSurface = Color(0xFF1A1923)
val RepertoireFloatingMenuSurface = Color(0xF51C1B25) // #1C1B25 @ 96%
val RepertoireNavBarSurface = Color(0xFF111115)
val RepertoireSurfaceVariant = Color(0xFF2A2930) // Flat Search Bar surface (no glass)

val RepertoireBorderSubtle = Color(0xFF2B2A36)
val RepertoireBorderStrong = Color(0xFF353445)
val RepertoireDivider = Color(0xFF23222E)
val RepertoireOutline = Color(0xFF353445)

val RepertoireOnSurface = Color(0xFFFFFFFF)
val RepertoireTextSecondary = Color(0xFFB5B5C4)
val RepertoireOnSurfaceVariant = Color(0xFFB5B5C4)
val RepertoireTextMuted = Color(0xFF868698)
val RepertoireTextHint = Color(0xFF5E5E70)

// -----------------------------------------------------------------------------
// Light Mode Surfaces, Borders & Text (Modo Presentación Claro & Glass Light)
// -----------------------------------------------------------------------------
val RepertoireLightBackground = Color(0xFFFFFFFF)
val RepertoireLightSurface = Color(0xFFF4F4F8)
val RepertoireLightInputSurface = Color(0xFFF2F2F7)
val RepertoireLightSurfaceVariant = Color(0xFFECECF2)
val RepertoireLightFloatingMenuSurface = Color(0xFFFFFFFF)
val RepertoireLightNavBarSurface = Color(0xFFF8F8FC)
val RepertoireLightBorderSubtle = Color(0xFFE0E0EA)
val RepertoireLightBorderStrong = Color(0xFFCFCFD9)
val RepertoireLightDivider = Color(0xFFE8E8F0)
val RepertoireLightOnSurface = Color(0xFF111115)
val RepertoireLightTextSecondary = Color(0xFF5C5C68)
val RepertoireLightTextMuted = Color(0xFF7A7A88)
val RepertoireLightTextHint = Color(0xFFA0A0AE)

// -----------------------------------------------------------------------------
// Semantic Colors
// -----------------------------------------------------------------------------
val RepertoireSuccess = Color(0xFF34D399)
val RepertoireSuccessLight = Color(0xFF059669)
val RepertoireWarning = Color(0xFFFBBF24)
val RepertoireWarningLight = Color(0xFFD97706)
val RepertoireError = Color(0xFFFF174F)
val RepertoireOnError = Color(0xFFFFFFFF)
val RepertoireSparkHighlight = Color(0xFFFFB3C6)

/**
 * Extended semantic color tokens covering surfaces, borders, dividers,
 * typography hierarchy, and musical accents beyond Material 3's ColorScheme.
 */
@Immutable
data class RepertoireExtendedColors(
    val isDark: Boolean,
    val backgroundBase: Color,
    val presentationBackground: Color,
    val cardSurface: Color,
    val cardSurfaceSolid: Color,
    val inputSurface: Color,
    val segmentTrackSurface: Color,
    val searchBarSurface: Color,
    val floatingMenuSurface: Color,
    val navBarSurface: Color,
    val iconBadgeSurface: Color,
    val chorusSurface: Color,
    val selectedSurface: Color,
    val borderSubtle: Color,
    val borderStrong: Color,
    val divider: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val textHint: Color,
    val chordAccent: Color,
    val success: Color,
    val warning: Color,
    val destructive: Color,
    val sparkHighlight: Color
)

val DarkRepertoireExtendedColors = RepertoireExtendedColors(
    isDark = true,
    backgroundBase = RepertoireBackground,
    presentationBackground = RepertoirePresentationDarkBg,
    cardSurface = RepertoireCardSurface,
    cardSurfaceSolid = RepertoireSurface,
    inputSurface = RepertoireInputSurface,
    segmentTrackSurface = RepertoireSegmentTrackSurface,
    searchBarSurface = RepertoireSurfaceVariant,
    floatingMenuSurface = RepertoireFloatingMenuSurface,
    navBarSurface = RepertoireNavBarSurface,
    iconBadgeSurface = RepertoireIconBadgeBg,
    chorusSurface = RepertoireChorusSurface,
    selectedSurface = RepertoireSelected,
    borderSubtle = RepertoireBorderSubtle,
    borderStrong = RepertoireBorderStrong,
    divider = RepertoireDivider,
    textPrimary = RepertoireOnSurface,
    textSecondary = RepertoireTextSecondary,
    textMuted = RepertoireTextMuted,
    textHint = RepertoireTextHint,
    chordAccent = RepertoirePink,
    success = RepertoireSuccess,
    warning = RepertoireWarning,
    destructive = RepertoirePink,
    sparkHighlight = RepertoireSparkHighlight
)

val LightRepertoireExtendedColors = RepertoireExtendedColors(
    isDark = false,
    backgroundBase = RepertoireLightBackground,
    presentationBackground = RepertoireLightBackground,
    cardSurface = RepertoireLightSurface,
    cardSurfaceSolid = RepertoireLightSurface,
    inputSurface = RepertoireLightInputSurface,
    segmentTrackSurface = RepertoireLightInputSurface,
    searchBarSurface = RepertoireLightSurfaceVariant,
    floatingMenuSurface = RepertoireLightFloatingMenuSurface,
    navBarSurface = RepertoireLightNavBarSurface,
    iconBadgeSurface = RepertoireIconBadgeBgLight,
    chorusSurface = RepertoireChorusSurfaceLight,
    selectedSurface = RepertoireSelectedLight,
    borderSubtle = RepertoireLightBorderSubtle,
    borderStrong = RepertoireLightBorderStrong,
    divider = RepertoireLightDivider,
    textPrimary = RepertoireLightOnSurface,
    textSecondary = RepertoireLightTextSecondary,
    textMuted = RepertoireLightTextMuted,
    textHint = RepertoireLightTextHint,
    chordAccent = RepertoirePinkLightMode,
    success = RepertoireSuccessLight,
    warning = RepertoireWarningLight,
    destructive = RepertoirePinkLightMode,
    sparkHighlight = RepertoireSparkHighlight
)
