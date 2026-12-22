package dev.aleosh.repertoire.core.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Reusable visual specification for frosted glass surfaces, buttons, pills,
 * avatar rings, and contextual menus derived from the Figma `Button / Glass` system.
 */
@Immutable
data class GlassSurfaceStyle(
    val fillColors: List<Color>,
    val sheenColors: List<Color>,
    val borderColors: List<Color>,
    val borderWidth: Dp = 1.25.dp,
    val contentColor: Color = Color.White,
    val shadowColor: Color = Color.Black.copy(alpha = 0.36f)
) {
    fun fillBrush(): Brush = Brush.linearGradient(
        colors = fillColors,
        start = Offset.Zero,
        end = Offset.Infinite
    )

    fun sheenBrush(): Brush? = if (sheenColors.size >= 2) {
        Brush.verticalGradient(colors = sheenColors)
    } else {
        null
    }

    fun borderBrush(): Brush = Brush.linearGradient(
        colors = borderColors,
        start = Offset.Zero,
        end = Offset.Infinite
    )
}

@Immutable
data class RepertoireGlassTokens(
    val neutral: GlassSurfaceStyle,
    val neutralPressed: GlassSurfaceStyle,
    val primary: GlassSurfaceStyle,
    val primaryPressed: GlassSurfaceStyle,
    val primaryPill: GlassSurfaceStyle,
    val menuSurface: GlassSurfaceStyle
)

val DarkRepertoireGlassTokens = RepertoireGlassTokens(
    neutral = GlassSurfaceStyle(
        fillColors = listOf(
            Color.White.copy(alpha = 0.24f),
            Color.White.copy(alpha = 0.10f),
            Color.White.copy(alpha = 0.18f)
        ),
        sheenColors = emptyList(),
        borderColors = listOf(
            Color.White.copy(alpha = 0.55f),
            Color.White.copy(alpha = 0.12f),
            Color.White.copy(alpha = 0.32f)
        ),
        borderWidth = 1.25.dp,
        contentColor = Color.White,
        shadowColor = Color.Black.copy(alpha = 0.36f)
    ),
    neutralPressed = GlassSurfaceStyle(
        fillColors = listOf(
            Color.White.copy(alpha = 0.14f),
            Color.White.copy(alpha = 0.06f),
            Color.White.copy(alpha = 0.12f)
        ),
        sheenColors = emptyList(),
        borderColors = listOf(
            Color.White.copy(alpha = 0.30f),
            Color.White.copy(alpha = 0.08f),
            Color.White.copy(alpha = 0.20f)
        ),
        borderWidth = 1.25.dp,
        contentColor = Color.White,
        shadowColor = Color.Black.copy(alpha = 0.22f)
    ),
    primary = GlassSurfaceStyle(
        fillColors = listOf(
            Color(0xFFFF3861).copy(alpha = 0.46f),
            RepertoirePink.copy(alpha = 0.30f),
            Color(0xFFD91440).copy(alpha = 0.38f)
        ),
        sheenColors = listOf(
            Color.White.copy(alpha = 0.26f),
            Color.Transparent,
            Color.White.copy(alpha = 0.06f)
        ),
        borderColors = listOf(
            Color.White.copy(alpha = 0.65f),
            Color.White.copy(alpha = 0.12f),
            Color(0xFFFF7394).copy(alpha = 0.32f)
        ),
        borderWidth = 1.25.dp,
        contentColor = Color.White,
        shadowColor = RepertoirePink.copy(alpha = 0.38f)
    ),
    primaryPressed = GlassSurfaceStyle(
        fillColors = listOf(
            Color(0xFFFF3861).copy(alpha = 0.55f),
            RepertoirePink.copy(alpha = 0.40f),
            Color(0xFFD91440).copy(alpha = 0.50f)
        ),
        sheenColors = listOf(
            Color.White.copy(alpha = 0.14f),
            Color.Transparent,
            Color.White.copy(alpha = 0.06f)
        ),
        borderColors = listOf(
            Color.White.copy(alpha = 0.30f),
            Color.White.copy(alpha = 0.08f),
            Color(0xFFFF7394).copy(alpha = 0.20f)
        ),
        borderWidth = 1.25.dp,
        contentColor = Color.White,
        shadowColor = Color.Black.copy(alpha = 0.22f)
    ),
    primaryPill = GlassSurfaceStyle(
        fillColors = listOf(
            Color(0xFFFF3861).copy(alpha = 0.88f),
            RepertoirePink.copy(alpha = 0.76f),
            Color(0xFFD91440).copy(alpha = 0.84f)
        ),
        sheenColors = listOf(
            Color.White.copy(alpha = 0.28f),
            Color.Transparent,
            Color.White.copy(alpha = 0.06f)
        ),
        borderColors = listOf(
            Color.White.copy(alpha = 0.68f),
            Color(0xFFFF809E).copy(alpha = 0.24f),
            Color(0xFFFF5980).copy(alpha = 0.44f)
        ),
        borderWidth = 1.2.dp,
        contentColor = Color.White,
        shadowColor = RepertoirePink.copy(alpha = 0.34f)
    ),
    menuSurface = GlassSurfaceStyle(
        fillColors = listOf(
            RepertoireFloatingMenuSurface,
            RepertoireFloatingMenuSurface
        ),
        sheenColors = emptyList(),
        borderColors = listOf(
            Color.White.copy(alpha = 0.36f),
            Color.White.copy(alpha = 0.12f),
            Color.White.copy(alpha = 0.24f)
        ),
        borderWidth = 1.dp,
        contentColor = Color.White,
        shadowColor = Color.Black.copy(alpha = 0.56f)
    )
)

val LightRepertoireGlassTokens = RepertoireGlassTokens(
    neutral = GlassSurfaceStyle(
        fillColors = listOf(
            Color.White.copy(alpha = 0.76f),
            Color.White.copy(alpha = 0.54f),
            Color(0xFFF5F5FF).copy(alpha = 0.66f)
        ),
        sheenColors = emptyList(),
        borderColors = listOf(
            Color.White.copy(alpha = 0.95f),
            Color.White.copy(alpha = 0.55f),
            Color(0xFF1F1A38).copy(alpha = 0.12f)
        ),
        borderWidth = 1.25.dp,
        contentColor = RepertoireLightOnSurface,
        shadowColor = Color(0xFF1A142E).copy(alpha = 0.12f)
    ),
    neutralPressed = GlassSurfaceStyle(
        fillColors = listOf(
            Color.White.copy(alpha = 0.52f),
            Color.White.copy(alpha = 0.38f),
            Color(0xFFF5F5FF).copy(alpha = 0.48f)
        ),
        sheenColors = emptyList(),
        borderColors = listOf(
            Color.White.copy(alpha = 0.95f),
            Color.White.copy(alpha = 0.55f),
            Color(0xFF1F1A38).copy(alpha = 0.16f)
        ),
        borderWidth = 1.25.dp,
        contentColor = RepertoireLightOnSurface,
        shadowColor = Color(0xFF1A142E).copy(alpha = 0.08f)
    ),
    primary = GlassSurfaceStyle(
        fillColors = listOf(
            Color(0xFFFF3D66).copy(alpha = 0.78f),
            RepertoirePink.copy(alpha = 0.70f),
            Color(0xFFEB1F4D).copy(alpha = 0.76f)
        ),
        sheenColors = listOf(
            Color.White.copy(alpha = 0.34f),
            Color.Transparent,
            Color.White.copy(alpha = 0.08f)
        ),
        borderColors = listOf(
            Color.White.copy(alpha = 0.78f),
            Color.White.copy(alpha = 0.22f),
            Color(0xFFFFA6BD).copy(alpha = 0.48f)
        ),
        borderWidth = 1.25.dp,
        contentColor = Color.White,
        shadowColor = RepertoirePink.copy(alpha = 0.30f)
    ),
    primaryPressed = GlassSurfaceStyle(
        fillColors = listOf(
            Color(0xFFFF3D66).copy(alpha = 0.88f),
            RepertoirePink.copy(alpha = 0.80f),
            Color(0xFFEB1F4D).copy(alpha = 0.86f)
        ),
        sheenColors = listOf(
            Color.White.copy(alpha = 0.16f),
            Color.Transparent,
            Color.White.copy(alpha = 0.08f)
        ),
        borderColors = listOf(
            Color.White.copy(alpha = 0.40f),
            Color.White.copy(alpha = 0.22f),
            Color(0xFFFFA6BD).copy(alpha = 0.48f)
        ),
        borderWidth = 1.25.dp,
        contentColor = Color.White,
        shadowColor = Color(0xFF1A142E).copy(alpha = 0.08f)
    ),
    primaryPill = GlassSurfaceStyle(
        fillColors = listOf(
            Color(0xFFFF3D66).copy(alpha = 0.90f),
            RepertoirePink.copy(alpha = 0.84f),
            Color(0xFFD90429).copy(alpha = 0.90f)
        ),
        sheenColors = listOf(
            Color.White.copy(alpha = 0.30f),
            Color.Transparent,
            Color.White.copy(alpha = 0.08f)
        ),
        borderColors = listOf(
            Color.White.copy(alpha = 0.78f),
            Color.White.copy(alpha = 0.25f),
            Color(0xFFFFA6BD).copy(alpha = 0.45f)
        ),
        borderWidth = 1.2.dp,
        contentColor = Color.White,
        shadowColor = RepertoirePink.copy(alpha = 0.26f)
    ),
    menuSurface = GlassSurfaceStyle(
        fillColors = listOf(
            Color.White.copy(alpha = 0.96f),
            Color.White.copy(alpha = 0.96f)
        ),
        sheenColors = emptyList(),
        borderColors = listOf(
            RepertoireLightBorderSubtle,
            RepertoireLightBorderSubtle
        ),
        borderWidth = 1.dp,
        contentColor = RepertoireLightOnSurface,
        shadowColor = Color(0xFF1A142E).copy(alpha = 0.14f)
    )
)
