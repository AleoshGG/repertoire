package dev.aleosh.repertoire.core.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RepertoireThemeTokensTest {

    @Test
    fun primaryBrandColor_isPreservedInDarkTheme() {
        assertEquals(Color(0xFFFF174F), RepertoirePink)
        assertEquals(RepertoirePink, DarkRepertoireColorScheme.primary)
        assertEquals(RepertoirePink, DarkRepertoireExtendedColors.chordAccent)
        assertEquals(RepertoirePink, DarkRepertoireExtendedColors.destructive)
    }

    @Test
    fun darkBackgroundAndGlowOpacities_matchApprovedFigmaStandard() {
        assertEquals(Color(0xFF0E0E13), DarkRepertoireGlowTokens.baseColor)
        assertTrue(DarkRepertoireGlowTokens.enabled)
        assertEquals(0.32f, DarkRepertoireGlowTokens.crimsonTop.opacity, 0.0001f)
        assertEquals(0.28f, DarkRepertoireGlowTokens.warmHighlight.opacity, 0.0001f)
        assertEquals(0.38f, DarkRepertoireGlowTokens.violetMid.opacity, 0.0001f)
        assertEquals(0.27f, DarkRepertoireGlowTokens.crimsonBottom.opacity, 0.0001f)
        assertEquals(4, DarkRepertoireGlowTokens.orbs.size)
    }

    @Test
    fun lightModeTokens_useHighContrastWhiteSurfaceAndDisableDarkGlows() {
        assertFalse(LightRepertoireExtendedColors.isDark)
        assertEquals(Color(0xFFFFFFFF), LightRepertoireExtendedColors.backgroundBase)
        assertEquals(Color(0xFFD90429), LightRepertoireExtendedColors.chordAccent)
        assertFalse(LightRepertoireGlowTokens.enabled)
    }

    @Test
    fun glassTokens_defineAllInteractiveStatesForDarkAndLight() {
        listOf(DarkRepertoireGlassTokens, LightRepertoireGlassTokens).forEach { tokens ->
            assertTrue(tokens.neutral.fillColors.size >= 2)
            assertTrue(tokens.neutralPressed.fillColors.size >= 2)
            assertTrue(tokens.primary.fillColors.size >= 2)
            assertTrue(tokens.primaryPressed.fillColors.size >= 2)
            assertTrue(tokens.primaryPill.fillColors.size >= 2)
            assertTrue(tokens.menuSurface.borderColors.size >= 2)
        }
    }
}
