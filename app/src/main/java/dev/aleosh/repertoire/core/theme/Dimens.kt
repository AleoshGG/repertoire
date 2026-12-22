package dev.aleosh.repertoire.core.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Standardized spacing, component sizing, border widths, and layout constraints
 * across the Repertoire 01 design system.
 */
@Immutable
data class RepertoireDimens(
    val screenHorizontal: Dp = 24.dp,
    val sectionGap: Dp = 16.dp,
    val itemGap: Dp = 12.dp,
    val chipGap: Dp = 8.dp,
    val labelControlGap: Dp = 6.dp,
    val cardPadding: Dp = 16.dp,
    val cardPaddingLarge: Dp = 18.dp,
    val primaryButtonHeight: Dp = 54.dp,
    val iconButtonSize: Dp = 40.dp,
    val compactIconButtonSize: Dp = 36.dp,
    val searchBarHeight: Dp = 44.dp,
    val inputHeight: Dp = 48.dp,
    val listRowMinHeight: Dp = 58.dp,
    val iconBadgeSize: Dp = 38.dp,
    val borderThin: Dp = 1.dp,
    val borderGlass: Dp = 1.25.dp,
    val dividerThickness: Dp = 1.dp,
    val contentMaxWidth: Dp = 600.dp
)

val DefaultRepertoireDimens = RepertoireDimens()
