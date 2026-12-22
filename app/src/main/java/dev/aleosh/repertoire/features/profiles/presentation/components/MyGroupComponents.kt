package dev.aleosh.repertoire.features.profiles.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import dev.aleosh.repertoire.features.profiles.presentation.model.GroupMember

@Composable
fun MyGroupTopBar(
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Mi grupo",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )

        // Ícono de compartir sólido (relleno del color principal + ícono blanco)
        Surface(
            onClick = onShareClick,
            shape = RoundedCornerShape(11.dp),
            color = MaterialTheme.colorScheme.primary
        ) {
            Box(
                modifier = Modifier.size(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = "Compartir grupo",
                    modifier = Modifier.size(19.dp),
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
fun WhatsAppGroupHero(
    groupName: String,
    memberCount: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(86.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.MusicNote,
                contentDescription = "Icono del grupo",
                modifier = Modifier.size(40.dp),
                tint = Color.White
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = groupName,
                color = Color.White,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Grupo • $memberCount integrantes",
                color = ProfileMutedText,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun GroupMembersListCard(
    admins: List<GroupMember>,
    regularMembers: List<GroupMember>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.background)
            .border(1.dp, ProfileCardBorder, RoundedCornerShape(18.dp))
            .padding(top = 12.dp, bottom = 8.dp)
    ) {
        if (admins.isNotEmpty()) {
            Text(
                text = "ADMINISTRADORES",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                color = ProfileMutedText,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp
            )

            admins.forEachIndexed { index, member ->
                GroupMemberRow(member = member)
                if (index < admins.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 70.dp, end = 16.dp),
                        thickness = 1.dp,
                        color = ProfileDividerColor
                    )
                }
            }
        }

        if (admins.isNotEmpty() && regularMembers.isNotEmpty()) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                thickness = 1.dp,
                color = ProfileDividerColor
            )
        }

        if (regularMembers.isNotEmpty()) {
            Text(
                text = "INTEGRANTES",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                color = ProfileMutedText,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp
            )

            regularMembers.forEachIndexed { index, member ->
                GroupMemberRow(member = member)
                if (index < regularMembers.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 70.dp, end = 16.dp),
                        thickness = 1.dp,
                        color = ProfileDividerColor
                    )
                }
            }
        }
    }
}

@Composable
private fun GroupMemberRow(
    member: GroupMember,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (member.isAdmin) MaterialTheme.colorScheme.primary else member.avatarColor)
                .border(
                    width = 1.dp,
                    color = if (member.isAdmin) MaterialTheme.colorScheme.primary else ProfileCardBorder,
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
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = member.name,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = member.hash,
                color = ProfileMutedText,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

private val ProfileCardBorder = Color(0xFF2B2A32)
private val ProfileDividerColor = Color(0xFF25252C)
private val ProfileMutedText = Color(0xFF8E8E96)
