package dev.aleosh.repertoire.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aleosh.repertoire.core.theme.RepertoireTheme

/**
 * Single translucent grouped dark card (`#14131A @ 92%`, `18.dp` radius, subtle border)
 * used across WeeklySchema, Rehearsal, Repertoire, PublishSchema, ChooseSong, PublishedSchemas,
 * and MyGroup.
 */
@Composable
fun RepertoireGroupedListCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = RepertoireTheme.colors
    val shapes = RepertoireTheme.shapes
    val dimens = RepertoireTheme.dimens

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shapes.card)
            .background(colors.cardSurface)
            .border(dimens.borderThin, colors.borderSubtle, shapes.card),
        content = content
    )
}

@Composable
fun RepertoireListRowDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier.padding(horizontal = 14.dp),
        thickness = RepertoireTheme.dimens.dividerThickness,
        color = RepertoireTheme.colors.divider
    )
}

/**
 * Standard rounded-square icon badge (`36.dp`, `#22141B` dark crimson tint) with filled icon.
 */
@Composable
fun RepertoireIconBadge(
    icon: ImageVector = Icons.Filled.MusicNote,
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false
) {
    val colors = RepertoireTheme.colors
    val badgeShape = RoundedCornerShape(10.dp)
    val bgColor = if (isHighlighted) {
        Color.White.copy(alpha = 0.22f)
    } else {
        colors.iconBadgeSurface
    }
    val tintColor = if (isHighlighted) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.primary
    }

    Box(
        modifier = modifier
            .size(36.dp)
            .clip(badgeShape)
            .background(bgColor)
            .then(
                if (isHighlighted) {
                    Modifier.border(1.dp, Color.White.copy(alpha = 0.35f), badgeShape)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = tintColor
        )
    }
}

/**
 * Matches Figma `List / SchemaSongRow` (`36:961`): overline moment label above song title.
 * Used in `ESQUEMA SEMANAL 01` and `PUBLICAR ESQUEMA 01`.
 */
@Composable
fun SchemaSongListRow(
    momentLabel: String,
    songTitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector = Icons.Filled.MusicNote,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val colors = RepertoireTheme.colors
    val dimens = RepertoireTheme.dimens

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = dimens.listRowMinHeight)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RepertoireIconBadge(icon = leadingIcon)

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = momentLabel,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = songTitle,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (trailingContent != null) {
            trailingContent()
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = colors.textMuted
            )
        }
    }
}

/**
 * Matches Figma `List / RehearsalRow` (`42:1033`): title above muted subtitle, configurable
 * trailing (`>`, `⋮`, or `👁`), and optional solid primary selection state (`ELEGIR CANTO 01`).
 */
@Composable
fun StandardCatalogListRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector = Icons.Filled.MusicNote,
    isSelected: Boolean = false,
    trailingContent: (@Composable (contentTint: Color) -> Unit)? = null
) {
    val colors = RepertoireTheme.colors
    val dimens = RepertoireTheme.dimens
    val rowBg = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
    val titleColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else colors.textPrimary
    val subtitleColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
    } else {
        colors.textMuted
    }
    val trailingTint = if (isSelected) MaterialTheme.colorScheme.onPrimary else colors.textMuted

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = dimens.listRowMinHeight)
            .background(rowBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RepertoireIconBadge(
            icon = leadingIcon,
            isHighlighted = isSelected
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = subtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (trailingContent != null) {
            trailingContent(trailingTint)
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = trailingTint
            )
        }
    }
}

/**
 * Standard section header row with title on the left and optional count/meta label on the right.
 */
@Composable
fun RepertoireListSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    countLabel: String? = null
) {
    val colors = RepertoireTheme.colors

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = colors.textPrimary
        )
        if (!countLabel.isNullOrBlank()) {
            Text(
                text = countLabel,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted
            )
        }
    }
}
