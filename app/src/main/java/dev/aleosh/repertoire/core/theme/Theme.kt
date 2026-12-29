package dev.aleosh.repertoire.core.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

val DarkRepertoireColorScheme = darkColorScheme(
    primary = RepertoirePink,
    onPrimary = RepertoireOnPink,
    primaryContainer = RepertoireSelected,
    onPrimaryContainer = RepertoirePink,
    secondary = RepertoirePink,
    onSecondary = RepertoireOnPink,
    secondaryContainer = RepertoireSelected,
    onSecondaryContainer = RepertoirePink,
    tertiary = RepertoireGlowViolet,
    onTertiary = RepertoireOnPink,
    background = RepertoireBackground,
    onBackground = RepertoireOnSurface,
    surface = RepertoireSurface,
    onSurface = RepertoireOnSurface,
    surfaceVariant = RepertoireSurfaceVariant,
    onSurfaceVariant = RepertoireOnSurfaceVariant,
    surfaceContainerLowest = RepertoireSurfaceLowest,
    surfaceContainerLow = RepertoireBackground,
    surfaceContainer = RepertoireSurface,
    surfaceContainerHigh = RepertoireInputSurface,
    surfaceContainerHighest = RepertoireSurfaceVariant,
    outline = RepertoireBorderStrong,
    outlineVariant = RepertoireBorderSubtle,
    error = RepertoireError,
    onError = RepertoireOnError,
    scrim = RepertoireSurfaceLowest
)

val LightRepertoireColorScheme = lightColorScheme(
    primary = RepertoirePinkLightMode,
    onPrimary = RepertoireOnPink,
    primaryContainer = RepertoireSelectedLight,
    onPrimaryContainer = RepertoirePinkLightMode,
    secondary = RepertoirePink,
    onSecondary = RepertoireOnPink,
    secondaryContainer = RepertoireSelectedLight,
    onSecondaryContainer = RepertoirePinkLightMode,
    tertiary = RepertoireGlowViolet,
    onTertiary = RepertoireOnPink,
    background = RepertoireLightBackground,
    onBackground = RepertoireLightOnSurface,
    surface = RepertoireLightSurface,
    onSurface = RepertoireLightOnSurface,
    surfaceVariant = RepertoireLightSurfaceVariant,
    onSurfaceVariant = RepertoireLightTextSecondary,
    surfaceContainerLowest = RepertoireLightBackground,
    surfaceContainerLow = RepertoireLightSurface,
    surfaceContainer = RepertoireLightInputSurface,
    surfaceContainerHigh = RepertoireLightSurfaceVariant,
    surfaceContainerHighest = RepertoireLightBorderSubtle,
    outline = RepertoireLightBorderStrong,
    outlineVariant = RepertoireLightBorderSubtle,
    error = RepertoirePinkLightMode,
    onError = RepertoireOnError,
    scrim = RepertoireLightOnSurface
)

val LocalRepertoireColors = staticCompositionLocalOf { DarkRepertoireExtendedColors }
val LocalRepertoireGlass = staticCompositionLocalOf { DarkRepertoireGlassTokens }
val LocalRepertoireGlow = staticCompositionLocalOf { DarkRepertoireGlowTokens }
val LocalRepertoireTypography = staticCompositionLocalOf { DefaultRepertoireExtendedTypography }
val LocalRepertoireShapes = staticCompositionLocalOf { DefaultRepertoireExtendedShapes }
val LocalRepertoireDimens = staticCompositionLocalOf { DefaultRepertoireDimens }

/**
 * Central accessor for Repertoire's custom design system tokens.
 * Use alongside [MaterialTheme] to avoid hardcoded UI values across screens.
 */
object RepertoireTheme {
    val colors: RepertoireExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalRepertoireColors.current

    val glass: RepertoireGlassTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalRepertoireGlass.current

    val glow: RepertoireGlowTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalRepertoireGlow.current

    val typography: RepertoireExtendedTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalRepertoireTypography.current

    val shapes: RepertoireExtendedShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalRepertoireShapes.current

    val dimens: RepertoireDimens
        @Composable
        @ReadOnlyComposable
        get() = LocalRepertoireDimens.current
}

@Composable
fun RepertoireTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkRepertoireColorScheme else LightRepertoireColorScheme
    val extendedColors = if (darkTheme) DarkRepertoireExtendedColors else LightRepertoireExtendedColors
    val glassTokens = if (darkTheme) DarkRepertoireGlassTokens else LightRepertoireGlassTokens
    val glowTokens = if (darkTheme) DarkRepertoireGlowTokens else LightRepertoireGlowTokens

    CompositionLocalProvider(
        LocalRepertoireColors provides extendedColors,
        LocalRepertoireGlass provides glassTokens,
        LocalRepertoireGlow provides glowTokens,
        LocalRepertoireTypography provides DefaultRepertoireExtendedTypography,
        LocalRepertoireShapes provides DefaultRepertoireExtendedShapes,
        LocalRepertoireDimens provides DefaultRepertoireDimens
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}

@Preview(name = "Repertoire Design System - Dark", showBackground = true, widthDp = 412, heightDp = 720)
@Composable
private fun RepertoireThemeDarkPreview() {
    RepertoireTheme(darkTheme = true) {
        RepertoireThemeShowcaseContent()
    }
}

@Preview(name = "Repertoire Design System - Light", showBackground = true, widthDp = 412, heightDp = 720)
@Composable
private fun RepertoireThemeLightPreview() {
    RepertoireTheme(darkTheme = false) {
        RepertoireThemeShowcaseContent()
    }
}

@Composable
private fun RepertoireThemeShowcaseContent() {
    val colors = RepertoireTheme.colors
    val glass = RepertoireTheme.glass
    val shapes = RepertoireTheme.shapes
    val dimens = RepertoireTheme.dimens

    RepertoireBackgroundBox(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(dimens.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(dimens.sectionGap)
        ) {
            Text(
                text = "Repertoire Design System",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary
            )

            // Grouped dark/light card sample
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shapes.card)
                    .background(colors.cardSurface)
                    .border(dimens.borderThin, colors.borderSubtle, shapes.card)
                    .padding(dimens.cardPadding),
                verticalArrangement = Arrangement.spacedBy(dimens.itemGap)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Jerusalén Ciudad Santa",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "G",
                        style = RepertoireTheme.typography.keyBadge,
                        color = colors.chordAccent
                    )
                }
                HorizontalDivider(thickness = dimens.dividerThickness, color = colors.divider)
                Text(
                    text = "G       D       C       G",
                    style = RepertoireTheme.typography.chord,
                    color = colors.chordAccent
                )
                Text(
                    text = "Por él somos pueblo reunido en fe",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary
                )
                Text(
                    text = "#7F3A-92C4",
                    style = RepertoireTheme.typography.codeHash,
                    color = colors.textMuted
                )
            }

            // Glass buttons sample
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimens.itemGap)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(dimens.primaryButtonHeight)
                        .clip(shapes.glassButton)
                        .background(glass.neutral.fillBrush())
                        .border(glass.neutral.borderWidth, glass.neutral.borderBrush(), shapes.glassButton),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Glass Neutral",
                        style = MaterialTheme.typography.labelLarge,
                        color = glass.neutral.contentColor
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(dimens.primaryButtonHeight)
                        .clip(shapes.glassButton)
                        .background(glass.primaryPill.fillBrush())
                        .border(glass.primaryPill.borderWidth, glass.primaryPill.borderBrush(), shapes.glassButton),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Glass Primary",
                        style = MaterialTheme.typography.labelLarge,
                        color = glass.primaryPill.contentColor
                    )
                }
            }
        }
    }
}
