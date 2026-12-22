package dev.aleosh.repertoire.core.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

/**
 * Semantic corner shapes mapped directly to the Figma 01 component hierarchy.
 */
@Immutable
data class RepertoireExtendedShapes(
    val badge: Shape = RoundedCornerShape(6.dp),
    val chip: Shape = RoundedCornerShape(10.dp),
    val control: Shape = RoundedCornerShape(12.dp),
    val segmentedTrack: Shape = RoundedCornerShape(13.dp),
    val searchBar: Shape = RoundedCornerShape(14.dp),
    val floatingMenu: Shape = RoundedCornerShape(14.dp),
    val primaryButton: Shape = RoundedCornerShape(14.dp),
    val glassButton: Shape = RoundedCornerShape(16.dp),
    val card: Shape = RoundedCornerShape(18.dp),
    val screen: Shape = RoundedCornerShape(20.dp),
    val pill: Shape = CircleShape
)

val DefaultRepertoireExtendedShapes = RepertoireExtendedShapes()
