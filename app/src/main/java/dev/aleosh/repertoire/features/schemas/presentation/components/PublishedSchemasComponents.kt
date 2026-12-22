package dev.aleosh.repertoire.features.schemas.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassMenu
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassMenuDivider
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassMenuItem
import dev.aleosh.repertoire.core.ui.components.RepertoireGroupedListCard
import dev.aleosh.repertoire.core.ui.components.RepertoireListRowDivider
import dev.aleosh.repertoire.core.ui.components.RepertoireListSectionHeader
import dev.aleosh.repertoire.core.ui.components.StandardCatalogListRow
import dev.aleosh.repertoire.features.schemas.presentation.model.PublishedSchemaItem
import dev.aleosh.repertoire.features.schemas.presentation.model.SchemaFilter

@Composable
fun PublishedSchemasListSection(
    schemas: List<PublishedSchemaItem>,
    selectedFilter: SchemaFilter,
    searchQuery: String,
    onOpenSchemaClick: (PublishedSchemaItem) -> Unit,
    onEditSchemaClick: (PublishedSchemaItem) -> Unit,
    onDeleteSchemaClick: (PublishedSchemaItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val sectionTitle = when (selectedFilter) {
        SchemaFilter.All -> "Todos los esquemas"
        SchemaFilter.Recent -> "Esquemas recientes"
        SchemaFilter.ToRehearse -> "Esquemas por ensayar"
    }
    val countLabel = "${schemas.size} ${if (schemas.size == 1) "esquema" else "esquemas"}"

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RepertoireListSectionHeader(
            title = sectionTitle,
            countLabel = countLabel
        )

        if (schemas.isEmpty()) {
            RepertoireGroupedListCard {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (searchQuery.isNotBlank()) {
                            "No se encontraron esquemas para \"$searchQuery\"."
                        } else {
                            "No hay esquemas disponibles en esta sección."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = RepertoireTheme.colors.textMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
            return
        }

        RepertoireGroupedListCard {
            schemas.forEachIndexed { index, schema ->
                key(schema.id) {
                    PublishedSchemaRowWithMenu(
                        schema = schema,
                        onOpenClick = { onOpenSchemaClick(schema) },
                        onEditClick = { onEditSchemaClick(schema) },
                        onDeleteClick = { onDeleteSchemaClick(schema) }
                    )
                    if (index < schemas.lastIndex) {
                        RepertoireListRowDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun PublishedSchemaRowWithMenu(
    schema: PublishedSchemaItem,
    onOpenClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val songCount = schema.slots.size

    StandardCatalogListRow(
        title = schema.name,
        subtitle = "$songCount ${if (songCount == 1) "canto" else "cantos"}",
        leadingIcon = Icons.AutoMirrored.Rounded.FormatListBulleted,
        onClick = onOpenClick,
        trailingContent = { tint ->
            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Opciones para ${schema.name}",
                        modifier = Modifier.size(18.dp),
                        tint = tint
                    )
                }

                RepertoireGlassMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    RepertoireGlassMenuItem(
                        text = "Editar",
                        icon = Icons.Filled.Edit,
                        onClick = {
                            menuExpanded = false
                            onEditClick()
                        }
                    )
                    RepertoireGlassMenuDivider()
                    RepertoireGlassMenuItem(
                        text = "Eliminar",
                        icon = Icons.Filled.Delete,
                        isDestructive = true,
                        onClick = {
                            menuExpanded = false
                            onDeleteClick()
                        }
                    )
                }
            }
        }
    )
}

@Composable
fun DeleteSchemaConfirmDialog(
    schemaName: String,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    val colors = RepertoireTheme.colors

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardSurfaceSolid,
        icon = {
            Icon(
                imageVector = Icons.Filled.Delete,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = colors.destructive
            )
        },
        title = {
            Text(
                text = "Eliminar esquema",
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary
            )
        },
        text = {
            Text(
                text = "¿Seguro que deseas eliminar \"$schemaName\"? Esta acción no se puede deshacer.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirmDelete) {
                Text(
                    text = "Eliminar",
                    color = colors.destructive,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancelar",
                    color = colors.textSecondary
                )
            }
        }
    )
}
