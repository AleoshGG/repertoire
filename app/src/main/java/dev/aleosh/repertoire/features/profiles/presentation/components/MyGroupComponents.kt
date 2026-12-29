package dev.aleosh.repertoire.features.profiles.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.VerifiedUser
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import dev.aleosh.repertoire.core.theme.RepertoireGlowViolet
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassMenu
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassMenuDivider
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassMenuItem
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassPillButton
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassVariant
import dev.aleosh.repertoire.core.ui.components.RepertoireGroupedListCard
import dev.aleosh.repertoire.features.profiles.presentation.model.GroupMember

/**
 * Group hero matching `MI GRUPO 01` (`58:1682`):
 * 104dp glass-ring avatar with gradient/photo + 30dp primary-glass camera badge,
 * group name, member count, and primary-glass pill "Invitar integrante".
 */
@Composable
fun GroupHeroHeader(
    groupName: String,
    memberCount: Int,
    avatarUri: String?,
    onPickPhotoClick: () -> Unit,
    onInviteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors
    val glassNeutral = RepertoireTheme.glass.neutral
    val glassPrimary = RepertoireTheme.glass.primaryPill
    val primaryColor = MaterialTheme.colorScheme.primary
    val primarySheen = glassPrimary.sheenBrush()

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(104.dp)
                .clickable(onClick = onPickPhotoClick),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(CircleShape)
                    .background(glassNeutral.fillBrush())
                    .border(1.4.dp, glassNeutral.borderBrush(), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    primaryColor,
                                    RepertoireGlowViolet.copy(alpha = 0.85f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (!avatarUri.isNullOrBlank()) {
                        AsyncImage(
                            model = avatarUri,
                            contentDescription = "Foto del grupo $groupName",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Groups,
                            contentDescription = "Foto del grupo",
                            modifier = Modifier.size(42.dp),
                            tint = Color.White
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(glassPrimary.fillBrush())
                    .then(if (primarySheen != null) Modifier.background(primarySheen) else Modifier)
                    .border(glassPrimary.borderWidth, glassPrimary.borderBrush(), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PhotoCamera,
                    contentDescription = "Cambiar foto del grupo",
                    modifier = Modifier.size(14.dp),
                    tint = glassPrimary.contentColor
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = groupName,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = "$memberCount ${if (memberCount == 1) "integrante" else "integrantes"}",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )
        }

        RepertoireGlassPillButton(
            onClick = onInviteClick,
            variant = RepertoireGlassVariant.PrimaryPill,
            shape = CircleShape,
            height = 42.dp,
            contentPadding = PaddingValues(horizontal = 22.dp),
            modifier = Modifier.padding(top = 4.dp)
        ) { contentColor ->
            Icon(
                imageVector = Icons.Filled.PersonAdd,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = contentColor
            )
            Text(
                text = "Invitar integrante",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = contentColor
            )
        }
    }
}

/**
 * Grouped dark card matching `MI GRUPO 01`: ADMINISTRADORES (N) and INTEGRANTES (N)
 * with strictly name + Fira Code `#hash`, and vertical 3-dots glass menu per member.
 */
@Composable
fun GroupMembersListCard(
    admins: List<GroupMember>,
    regularMembers: List<GroupMember>,
    onToggleAdminClick: (GroupMember) -> Unit,
    onRemoveMemberClick: (GroupMember) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors

    RepertoireGroupedListCard(modifier = modifier) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            if (admins.isNotEmpty()) {
                MemberSectionHeader(
                    title = "ADMINISTRADORES",
                    count = admins.size
                )
                admins.forEachIndexed { index, member ->
                    GroupMemberRow(
                        member = member,
                        onToggleAdminClick = { onToggleAdminClick(member) },
                        onRemoveMemberClick = { onRemoveMemberClick(member) }
                    )
                    if (index < admins.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 70.dp, end = 16.dp),
                            thickness = RepertoireTheme.dimens.dividerThickness,
                            color = colors.divider
                        )
                    }
                }
            }

            if (admins.isNotEmpty() && regularMembers.isNotEmpty()) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    thickness = RepertoireTheme.dimens.dividerThickness,
                    color = colors.divider
                )
            }

            if (regularMembers.isNotEmpty()) {
                MemberSectionHeader(
                    title = "INTEGRANTES",
                    count = regularMembers.size
                )
                regularMembers.forEachIndexed { index, member ->
                    GroupMemberRow(
                        member = member,
                        onToggleAdminClick = { onToggleAdminClick(member) },
                        onRemoveMemberClick = { onRemoveMemberClick(member) }
                    )
                    if (index < regularMembers.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 70.dp, end = 16.dp),
                            thickness = RepertoireTheme.dimens.dividerThickness,
                            color = colors.divider
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MemberSectionHeader(
    title: String,
    count: Int
) {
    val colors = RepertoireTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = RepertoireTheme.typography.sectionOverline,
            color = colors.textMuted
        )
        Text(
            text = count.toString(),
            style = RepertoireTheme.typography.sectionOverline,
            color = colors.textMuted
        )
    }
}

@Composable
private fun GroupMemberRow(
    member: GroupMember,
    onToggleAdminClick: () -> Unit,
    onRemoveMemberClick: () -> Unit
) {
    val colors = RepertoireTheme.colors
    val primaryColor = MaterialTheme.colorScheme.primary
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (member.isAdmin) colors.selectedSurface else member.avatarColor)
                .border(
                    width = if (member.isAdmin) 1.2.dp else RepertoireTheme.dimens.borderThin,
                    color = if (member.isAdmin) primaryColor else colors.borderSubtle,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (!member.avatarUri.isNullOrBlank()) {
                AsyncImage(
                    model = member.avatarUri,
                    contentDescription = "Foto de ${member.name}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    text = member.initials,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (member.isAdmin) primaryColor else colors.textPrimary
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = member.name,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = member.hash,
                style = RepertoireTheme.typography.codeHash,
                color = colors.textMuted,
                maxLines = 1
            )
        }

        Box {
            IconButton(
                onClick = { menuExpanded = true },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "Opciones para ${member.name}",
                    modifier = Modifier.size(18.dp),
                    tint = colors.textMuted
                )
            }

            RepertoireGlassMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {
                RepertoireGlassMenuItem(
                    text = if (member.isAdmin) "Quitar administrador" else "Hacer administrador",
                    icon = Icons.Filled.VerifiedUser,
                    onClick = {
                        menuExpanded = false
                        onToggleAdminClick()
                    }
                )
                RepertoireGlassMenuDivider()
                RepertoireGlassMenuItem(
                    text = "Eliminar miembro",
                    icon = Icons.Filled.PersonRemove,
                    isDestructive = true,
                    onClick = {
                        menuExpanded = false
                        onRemoveMemberClick()
                    }
                )
            }
        }
    }
}

@Composable
fun RemoveMemberConfirmationDialog(
    memberName: String,
    onDismiss: () -> Unit,
    onConfirmRemove: () -> Unit
) {
    val colors = RepertoireTheme.colors

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardSurfaceSolid,
        title = {
            Text(
                text = "Eliminar miembro",
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary
            )
        },
        text = {
            Text(
                text = "¿Seguro que deseas eliminar a $memberName del grupo?",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirmRemove) {
                Text(
                    text = "Eliminar",
                    color = colors.destructive,
                    fontWeight = FontWeight.SemiBold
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
