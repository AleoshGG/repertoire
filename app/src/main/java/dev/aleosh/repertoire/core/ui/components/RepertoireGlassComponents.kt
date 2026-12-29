package dev.aleosh.repertoire.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aleosh.repertoire.core.theme.GlassSurfaceStyle
import dev.aleosh.repertoire.core.theme.RepertoireTheme

enum class RepertoireGlassVariant {
    Neutral,
    Primary,
    PrimaryPill
}

@Composable
private fun resolveGlassStyle(
    variant: RepertoireGlassVariant,
    pressed: Boolean
): GlassSurfaceStyle {
    val glass = RepertoireTheme.glass
    return when (variant) {
        RepertoireGlassVariant.Neutral -> if (pressed) glass.neutralPressed else glass.neutral
        RepertoireGlassVariant.Primary -> if (pressed) glass.primaryPressed else glass.primary
        RepertoireGlassVariant.PrimaryPill -> if (pressed) glass.primaryPressed else glass.primaryPill
    }
}

/**
 * Low-level frosted glass container driven by [RepertoireTheme.glass] tokens.
 */
@Composable
fun RepertoireGlassSurface(
    modifier: Modifier = Modifier,
    variant: RepertoireGlassVariant = RepertoireGlassVariant.Neutral,
    shape: Shape = RepertoireTheme.shapes.control,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.(contentColor: Color) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val style = resolveGlassStyle(variant = variant, pressed = isPressed && enabled)
    val sheen = style.sheenBrush()

    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .clip(shape)
            .background(style.fillBrush())
            .then(if (sheen != null) Modifier.background(sheen) else Modifier)
            .border(style.borderWidth, style.borderBrush(), shape)
            .then(clickModifier),
        contentAlignment = contentAlignment
    ) {
        content(style.contentColor)
    }
}

/**
 * Square frosted glass icon button (e.g. X close, theme toggle, `+` add action, stepper arrows).
 */
@Composable
fun RepertoireGlassIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: RepertoireGlassVariant = RepertoireGlassVariant.Neutral,
    size: Dp = RepertoireTheme.dimens.iconButtonSize,
    iconSize: Dp = 20.dp,
    shape: Shape = RepertoireTheme.shapes.control,
    enabled: Boolean = true
) {
    RepertoireGlassSurface(
        modifier = modifier.size(size),
        variant = variant,
        shape = shape,
        onClick = onClick,
        enabled = enabled
    ) { contentColor ->
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(iconSize),
            tint = contentColor
        )
    }
}

/**
 * Pill or rounded glass button with flexible row content (e.g. LIVE, Audio, Metrónomo, Empezar ensayo).
 */
@Composable
fun RepertoireGlassPillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: RepertoireGlassVariant = RepertoireGlassVariant.Neutral,
    shape: Shape = RepertoireTheme.shapes.control,
    height: Dp = 40.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp),
    enabled: Boolean = true,
    content: @Composable RowScope.(contentColor: Color) -> Unit
) {
    RepertoireGlassSurface(
        modifier = modifier.height(height),
        variant = variant,
        shape = shape,
        onClick = onClick,
        enabled = enabled
    ) { contentColor ->
        Row(
            modifier = Modifier.padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            content(contentColor)
        }
    }
}

/**
 * Dual glass icon container with center vertical hairline divider (e.g. ZoomOut|ZoomIn and Prev|Next).
 */
@Composable
fun RepertoireGlassDualButton(
    leftIcon: ImageVector,
    leftContentDescription: String,
    leftEnabled: Boolean,
    onLeftClick: () -> Unit,
    rightIcon: ImageVector,
    rightContentDescription: String,
    rightEnabled: Boolean,
    onRightClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 42.dp,
    iconSize: Dp = 20.dp
) {
    val colors = RepertoireTheme.colors

    RepertoireGlassSurface(
        modifier = modifier.height(height),
        variant = RepertoireGlassVariant.Neutral,
        shape = RepertoireTheme.shapes.control
    ) { contentColor ->
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 44.dp, height = height)
                    .clickable(enabled = leftEnabled, onClick = onLeftClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = leftIcon,
                    contentDescription = leftContentDescription,
                    modifier = Modifier
                        .size(iconSize)
                        .alpha(if (leftEnabled) 1f else 0.3f),
                    tint = contentColor
                )
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(18.dp)
                    .background(colors.borderStrong.copy(alpha = 0.65f))
            )

            Box(
                modifier = Modifier
                    .size(width = 44.dp, height = height)
                    .clickable(enabled = rightEnabled, onClick = onRightClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = rightIcon,
                    contentDescription = rightContentDescription,
                    modifier = Modifier
                        .size(iconSize)
                        .alpha(if (rightEnabled) 1f else 0.3f),
                    tint = contentColor
                )
            }
        }
    }
}

/**
 * Shared glass transpose capsule `[↓ -½ | Key | ↑ +½]` reused in RehearsalMode and SongEditor.
 */
@Composable
fun RepertoireTransposeControl(
    currentKeyLabel: String,
    onTransposeDown: () -> Unit,
    onTransposeUp: () -> Unit,
    modifier: Modifier = Modifier,
    onResetKey: (() -> Unit)? = null
) {
    val colors = RepertoireTheme.colors

    RepertoireGlassSurface(
        modifier = modifier.height(40.dp),
        variant = RepertoireGlassVariant.Neutral,
        shape = RepertoireTheme.shapes.control
    ) { contentColor ->
        Row(
            modifier = Modifier.padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onTransposeDown)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ArrowDownward,
                    contentDescription = "Bajar semitono",
                    modifier = Modifier.size(14.dp),
                    tint = contentColor
                )
                Text(
                    text = "-½",
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor
                )
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(16.dp)
                    .background(colors.borderStrong.copy(alpha = 0.65f))
            )

            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 34.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .then(
                        if (onResetKey != null) Modifier.clickable(onClick = onResetKey)
                        else Modifier
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = currentKeyLabel,
                    style = RepertoireTheme.typography.keyBadge.copy(fontSize = 13.sp),
                    color = colors.chordAccent
                )
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(16.dp)
                    .background(colors.borderStrong.copy(alpha = 0.65f))
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onTransposeUp)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ArrowUpward,
                    contentDescription = "Subir semitono",
                    modifier = Modifier.size(14.dp),
                    tint = contentColor
                )
                Text(
                    text = "+½",
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor
                )
            }
        }
    }
}

/**
 * Floating translucent glass menu aligned with Figma 01 dropdowns (LIVE, Home ⋮, Repertoire ⋮, Group ⋮).
 */
@Composable
fun RepertoireGlassMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val menuStyle = RepertoireTheme.glass.menuSurface
    val shape = RepertoireTheme.shapes.floatingMenu

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier
            .widthIn(min = 188.dp)
            .clip(shape)
            .background(menuStyle.fillBrush())
            .border(menuStyle.borderWidth, menuStyle.borderBrush(), shape),
        shape = shape,
        containerColor = Color.Transparent,
        tonalElevation = 0.dp,
        shadowElevation = 12.dp
    ) {
        Column(
            modifier = Modifier.padding(vertical = 4.dp),
            content = content
        )
    }
}

@Composable
fun RepertoireGlassMenuItem(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDestructive: Boolean = false,
    isHighlighted: Boolean = false,
    enabled: Boolean = true
) {
    val colors = RepertoireTheme.colors
    val tintColor = when {
        !enabled -> colors.textMuted.copy(alpha = 0.45f)
        isDestructive -> colors.destructive
        isHighlighted -> MaterialTheme.colorScheme.primary
        else -> colors.textPrimary
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = tintColor
        )
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = if (isHighlighted || isDestructive) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = tintColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun RepertoireGlassMenuDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier.padding(vertical = 4.dp),
        thickness = RepertoireTheme.dimens.dividerThickness,
        color = RepertoireTheme.colors.divider
    )
}

/**
 * Responsive brand primary CTA button (`54.dp`, `14.dp` radius):
 * - On compact/small portrait devices (`< 520.dp`), spans the full available width for effortless tapping.
 * - On tablets and landscape/wide layouts (`>= 520.dp`), caps width at `360.dp` centered horizontally.
 */
@Composable
fun RepertoirePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    trailingIcon: ImageVector? = null
) {
    val dimens = RepertoireTheme.dimens
    val shapes = RepertoireTheme.shapes

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val buttonWidthModifier = if (maxWidth >= 520.dp) {
            Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth()
        } else {
            Modifier.fillMaxWidth()
        }

        Surface(
            onClick = onClick,
            enabled = enabled,
            modifier = buttonWidthModifier
                .height(dimens.primaryButtonHeight)
                .alpha(if (enabled) 1f else 0.5f),
            shape = shapes.primaryButton,
            color = MaterialTheme.colorScheme.primary
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
                if (trailingIcon != null) {
                    Icon(
                        imageVector = trailingIcon,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(18.dp),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}
