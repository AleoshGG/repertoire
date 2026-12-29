package dev.aleosh.repertoire.core.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.math.max

/**
 * Specification for a single ambient radial glow orb on the nocturnal backdrop.
 * Coordinates and radius fractions are normalized against the Figma 01 reference canvas (430 x 932).
 */
@Immutable
data class GlowOrbSpec(
    val color: Color,
    val opacity: Float,
    val centerXFraction: Float,
    val centerYFraction: Float,
    val radiusWidthFraction: Float
)

/**
 * Approved nocturnal background configuration for the Repertoire 01 design system:
 * - Glow Crimson Top: 32%
 * - Glow Warm Highlight: 28%
 * - Glow Violet Mid: 38%
 * - Glow Crimson Bottom: 27%
 */
@Immutable
data class RepertoireGlowTokens(
    val baseColor: Color,
    val enabled: Boolean,
    val crimsonTop: GlowOrbSpec,
    val warmHighlight: GlowOrbSpec,
    val violetMid: GlowOrbSpec,
    val crimsonBottom: GlowOrbSpec
) {
    val orbs: List<GlowOrbSpec>
        get() = listOf(crimsonTop, warmHighlight, violetMid, crimsonBottom)
}

// Reference Figma viewport: 430 x 932
// Centers = (x + size/2) / 430 and (y + size/2) / 932; radii include layer blur spread.
val DarkRepertoireGlowTokens = RepertoireGlowTokens(
    baseColor = RepertoireBackground,
    enabled = true,
    crimsonTop = GlowOrbSpec(
        color = RepertoireGlowCrimson,
        opacity = 0.32f,
        centerXFraction = 0.291f,   // (-50 + 175) / 430
        centerYFraction = 0.145f,   // (-40 + 175) / 932
        radiusWidthFraction = 0.72f // (175 + 115) / 430 * soft radial falloff
    ),
    warmHighlight = GlowOrbSpec(
        color = RepertoireGlowWarm,
        opacity = 0.28f,
        centerXFraction = 0.779f,   // (205 + 130) / 430
        centerYFraction = 0.370f,   // (215 + 130) / 932
        radiusWidthFraction = 0.56f
    ),
    violetMid = GlowOrbSpec(
        color = RepertoireGlowViolet,
        opacity = 0.38f,
        centerXFraction = 0.314f,   // (-50 + 185) / 430
        centerYFraction = 0.687f,   // (455 + 185) / 932
        radiusWidthFraction = 0.76f
    ),
    crimsonBottom = GlowOrbSpec(
        color = RepertoireGlowCrimson,
        opacity = 0.27f,
        centerXFraction = 0.779f,   // (185 + 150) / 430
        centerYFraction = 0.858f,   // (650 + 150) / 932
        radiusWidthFraction = 0.64f
    )
)

val LightRepertoireGlowTokens = RepertoireGlowTokens(
    baseColor = RepertoireLightBackground,
    enabled = false,
    crimsonTop = DarkRepertoireGlowTokens.crimsonTop.copy(opacity = 0f),
    warmHighlight = DarkRepertoireGlowTokens.warmHighlight.copy(opacity = 0f),
    violetMid = DarkRepertoireGlowTokens.violetMid.copy(opacity = 0f),
    crimsonBottom = DarkRepertoireGlowTokens.crimsonBottom.copy(opacity = 0f)
)

/**
 * Draws the standard Repertoire nocturnal backdrop with GPU-cached radial gradients.
 * Avoids live [Modifier.blur] so scrolling stays smooth at 60/120 FPS on API 29+.
 */
fun Modifier.repertoireGlowBackground(
    tokens: RepertoireGlowTokens = DarkRepertoireGlowTokens
): Modifier = drawWithCache {
    val base = tokens.baseColor
    val width = size.width
    val height = size.height
    val referenceSpan = max(width, 1f)

    val cachedOrbs = if (tokens.enabled && width > 0f && height > 0f) {
        tokens.orbs.map { orb ->
            val center = Offset(
                x = width * orb.centerXFraction,
                y = height * orb.centerYFraction
            )
            val radius = max(referenceSpan * orb.radiusWidthFraction, 1f)
            val brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to orb.color.copy(alpha = orb.opacity),
                    0.45f to orb.color.copy(alpha = orb.opacity * 0.55f),
                    0.78f to orb.color.copy(alpha = orb.opacity * 0.14f),
                    1.0f to Color.Transparent
                ),
                center = center,
                radius = radius
            )
            Triple(brush, center, radius)
        }
    } else {
        emptyList()
    }

    onDrawBehind {
        drawRect(color = base)
        cachedOrbs.forEach { (brush, center, radius) ->
            drawCircle(brush = brush, radius = radius, center = center)
        }
    }
}

/**
 * Standard full-screen container using the active [RepertoireTheme.glow] backdrop tokens.
 */
@Composable
fun RepertoireBackgroundBox(
    modifier: Modifier = Modifier,
    glowTokens: RepertoireGlowTokens = RepertoireTheme.glow,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.repertoireGlowBackground(glowTokens),
        content = content
    )
}
