package dev.aleosh.repertoire.features.songs.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassIconButton
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassMenu
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassMenuDivider
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassMenuItem
import dev.aleosh.repertoire.features.songs.presentation.model.RepertoireSongItem
import dev.aleosh.repertoire.features.songs.presentation.model.SongSection

@Composable
fun SongDetailHeaderWithMenu(
    title: String,
    subtitle: String,
    onDetailsClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            RepertoireGlassIconButton(
                icon = Icons.Rounded.MoreVert,
                contentDescription = "Opciones del canto",
                onClick = { menuExpanded = true }
            )

            RepertoireGlassMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {
                RepertoireGlassMenuItem(
                    text = "Detalles",
                    icon = Icons.Filled.Info,
                    onClick = {
                        menuExpanded = false
                        onDetailsClick()
                    }
                )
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

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary
            )
            Text(
                text = subtitle,
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted
            )
        }
    }
}

@Composable
fun SongDetailSectionCard(
    section: SongSection,
    badgeLabel: String,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors
    val primary = MaterialTheme.colorScheme.primary
    val cardShape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(if (section.isChorus) colors.chorusSurface else colors.cardSurface)
            .border(
                width = 1.dp,
                color = if (section.isChorus) primary.copy(alpha = 0.45f) else colors.borderSubtle,
                shape = cardShape
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(if (section.isChorus) colors.selectedSurface else colors.inputSurface)
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = badgeLabel,
                style = RepertoireTheme.typography.tagBadge,
                color = if (section.isChorus) primary else colors.textSecondary
            )
        }

        PresentationSongSectionBlock(section = section)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SongDetailsModalDialog(
    song: RepertoireSongItem,
    sectionCount: Int,
    onDismiss: () -> Unit,
    onEditClick: () -> Unit
) {
    val colors = RepertoireTheme.colors
    val primary = MaterialTheme.colorScheme.primary
    val characteristics = song.activeCharacteristics()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardSurfaceSolid,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Detalles del canto",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Editar canto",
                        modifier = Modifier.size(20.dp),
                        tint = colors.textPrimary
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DetailInfoRow(label = "Nombre", value = song.title)
                DetailInfoRow(label = "Tonalidad", value = song.musicalKey)
                DetailInfoRow(label = "Litúrgico", value = if (song.isLiturgical) "Sí" else "No")
                if (song.isLiturgical) {
                    DetailInfoRow(label = "Tiempo litúrgico", value = song.liturgicalSeason)
                    DetailInfoRow(label = "Momento", value = song.categoryLabel)
                }
                DetailInfoRow(
                    label = "Estructura",
                    value = "$sectionCount ${if (sectionCount == 1) "sección" else "secciones"}"
                )

                if (characteristics.isNotEmpty()) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 2.dp),
                        thickness = 1.dp,
                        color = colors.divider
                    )
                    Text(
                        text = "Características y usos",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        characteristics.forEach { tag ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(colors.selectedSurface)
                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = primary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cerrar",
                    color = primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    )
}

@Composable
private fun DetailInfoRow(
    label: String,
    value: String
) {
    val colors = RepertoireTheme.colors

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = colors.textPrimary
        )
    }
}

@Composable
fun DeleteSongConfirmDialog(
    songTitle: String,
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
                text = "Eliminar canto",
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary
            )
        },
        text = {
            Text(
                text = "¿Seguro que deseas eliminar \"$songTitle\" del repertorio? Esta acción no se puede deshacer.",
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
