package dev.aleosh.repertoire.features.schemas.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassIconButton
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassMenu
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassMenuItem
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassVariant
import dev.aleosh.repertoire.core.ui.components.clearFocusOnKeyboardDismiss

/**
 * Template dropdown + primary glass `+` button matching `PUBLICAR ESQUEMA 01` (`55:1375`).
 */
@Composable
fun SchemaTemplateSelectorRow(
    selectedTemplateName: String,
    templateNames: List<String>,
    onTemplateSelected: (String) -> Unit,
    onAddSlotClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors
    val shapes = RepertoireTheme.shapes
    val dimens = RepertoireTheme.dimens
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "Plantilla",
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimens.inputHeight)
                        .clip(shapes.control)
                        .background(colors.inputSurface)
                        .border(dimens.borderThin, colors.borderStrong, shapes.control)
                        .clickable { expanded = true }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = selectedTemplateName,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Seleccionar plantilla",
                        modifier = Modifier.size(20.dp),
                        tint = colors.textSecondary
                    )
                }

                RepertoireGlassMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    templateNames.forEach { name ->
                        RepertoireGlassMenuItem(
                            text = name,
                            icon = Icons.Rounded.Check,
                            isHighlighted = name == selectedTemplateName,
                            onClick = {
                                expanded = false
                                onTemplateSelected(name)
                            }
                        )
                    }
                }
            }

            RepertoireGlassIconButton(
                icon = Icons.Rounded.Add,
                contentDescription = "Agregar momento al esquema",
                onClick = onAddSlotClick,
                variant = RepertoireGlassVariant.PrimaryPill,
                size = dimens.inputHeight
            )
        }
    }
}

/**
 * Schema name input matching `PUBLICAR ESQUEMA 01` (`55:1375`).
 */
@Composable
fun SchemaNameInputField(
    value: String,
    onValueChange: (String) -> Unit,
    showError: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors
    val shapes = RepertoireTheme.shapes
    val dimens = RepertoireTheme.dimens
    val primary = MaterialTheme.colorScheme.primary
    var isFocused by remember { mutableStateOf(false) }

    val borderColor by animateColorAsState(
        targetValue = when {
            showError -> colors.destructive
            isFocused -> primary
            else -> colors.borderStrong
        },
        animationSpec = tween(160),
        label = "schema name border"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "Nombre del esquema",
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(dimens.inputHeight)
                .clip(shapes.control)
                .background(colors.inputSurface)
                .border(dimens.borderThin, borderColor, shapes.control)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) {
                Text(
                    text = "Ej. Misa Domingo de Adviento",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textHint
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { isFocused = it.isFocused }
                    .clearFocusOnKeyboardDismiss(),
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Medium
                ),
                cursorBrush = SolidColor(primary)
            )
        }

        if (showError) {
            Text(
                text = "Ingresa un nombre para identificar este esquema",
                style = MaterialTheme.typography.bodySmall,
                color = colors.destructive
            )
        }
    }
}
