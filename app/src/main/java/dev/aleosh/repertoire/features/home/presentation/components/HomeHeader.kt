package dev.aleosh.repertoire.features.home.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import dev.aleosh.repertoire.core.theme.RepertoireBackgroundBox
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassMenu
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassMenuDivider
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassMenuItem

/**
 * Header matching `HOME 01`: circular avatar + greeting & parish/group subtitle (both
 * tappable to open Profile), plus right vertical 3-dots glass menu for Profile, Group,
 * Switch Account, and Waiting screen.
 */
@Composable
fun HomeHeader(
    userName: String,
    onProfileClick: () -> Unit,
    onMyGroupClick: () -> Unit,
    onSwitchAccountClick: () -> Unit,
    onWaitingInvitationClick: () -> Unit,
    modifier: Modifier = Modifier,
    groupSubtitle: String = "Ascensión del Señor",
    avatarUrl: String? = null
) {
    val colors = RepertoireTheme.colors
    var menuExpanded by remember { mutableStateOf(false) }
    val firstName = remember(userName) {
        userName.trim().substringBefore(" ").ifBlank { userName }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onProfileClick)
                .padding(vertical = 2.dp, horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UserAvatar(
                userName = userName,
                avatarUrl = avatarUrl
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = "Hola $firstName",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = groupSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Box {
            IconButton(
                onClick = { menuExpanded = true },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "Más opciones",
                    modifier = Modifier.size(22.dp),
                    tint = colors.textPrimary
                )
            }

            RepertoireGlassMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {
                RepertoireGlassMenuItem(
                    text = "Mi perfil",
                    icon = Icons.Filled.Person,
                    onClick = {
                        menuExpanded = false
                        onProfileClick()
                    }
                )
                RepertoireGlassMenuItem(
                    text = "Mi grupo",
                    icon = Icons.Filled.Groups,
                    onClick = {
                        menuExpanded = false
                        onMyGroupClick()
                    }
                )
                RepertoireGlassMenuDivider()
                RepertoireGlassMenuItem(
                    text = "Cambiar de cuenta",
                    icon = Icons.Rounded.SwapHoriz,
                    onClick = {
                        menuExpanded = false
                        onSwitchAccountClick()
                    }
                )
                RepertoireGlassMenuItem(
                    text = "Página de espera",
                    icon = Icons.Filled.HourglassTop,
                    onClick = {
                        menuExpanded = false
                        onWaitingInvitationClick()
                    }
                )
            }
        }
    }
}

@Composable
private fun UserAvatar(
    userName: String,
    avatarUrl: String?
) {
    val colors = RepertoireTheme.colors
    val avatarModifier = Modifier
        .size(44.dp)
        .clip(CircleShape)
        .border(1.dp, colors.borderStrong, CircleShape)

    if (avatarUrl.isNullOrBlank()) {
        Box(
            modifier = avatarModifier.background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = userName.trim().firstOrNull()?.uppercaseChar()?.toString().orEmpty(),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    } else {
        AsyncImage(
            model = avatarUrl,
            contentDescription = "Foto de perfil de $userName",
            modifier = avatarModifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}

@Preview(name = "HomeHeader 01", showBackground = true, widthDp = 430)
@Composable
private fun HomeHeaderPreview() {
    RepertoireTheme {
        RepertoireBackgroundBox(modifier = Modifier.padding(24.dp)) {
            HomeHeader(
                userName = "Alexis Guzmán",
                onProfileClick = {},
                onMyGroupClick = {},
                onSwitchAccountClick = {},
                onWaitingInvitationClick = {}
            )
        }
    }
}
