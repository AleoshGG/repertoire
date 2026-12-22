package dev.aleosh.repertoire.features.home.presentation.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoirePrimaryButton

/**
 * Top identity bar matching `PÁGINA DE ESPERA 01` (`33:1019`): translucent dark card,
 * circular user avatar, name + monospace hash, and primary copy button.
 */
@Composable
fun WaitingUserIdentityCard(
    nickname: String,
    hash: String,
    initials: String,
    avatarUri: String?,
    onCopyHashClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors
    val shapes = RepertoireTheme.shapes
    val dimens = RepertoireTheme.dimens

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shapes.glassButton)
            .background(colors.cardSurface)
            .border(dimens.borderThin, colors.borderSubtle, shapes.glassButton)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            if (!avatarUri.isNullOrBlank()) {
                AsyncImage(
                    model = avatarUri,
                    contentDescription = "Foto de perfil",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = nickname,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = hash,
                style = RepertoireTheme.typography.codeHash.copy(fontSize = 12.sp),
                color = colors.textSecondary,
                maxLines = 1
            )
        }

        Surface(
            onClick = onCopyHashClick,
            shape = shapes.chip,
            color = MaterialTheme.colorScheme.primary
        ) {
            Box(
                modifier = Modifier.size(36.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = "Copiar hash",
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

/**
 * Center invitation graphic matching `PÁGINA DE ESPERA 01` (`33:1028`):
 * outer subtle glass ring (164dp), frosted inner glass ring (124dp), and solid primary
 * mail core (78dp) with filled white mail icon.
 */
@Composable
fun WaitingInvitationHero(
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors
    val glassNeutral = RepertoireTheme.glass.neutral

    val pulseTransition = rememberInfiniteTransition(label = "waiting pulse")
    val outerScale by pulseTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "outer pulse scale"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Box(
            modifier = Modifier.size(168.dp),
            contentAlignment = Alignment.Center
        ) {
            // Outer subtle glass halo
            Box(
                modifier = Modifier
                    .size(164.dp)
                    .scale(outerScale)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
            )
            // Frosted glass ring
            Box(
                modifier = Modifier
                    .size(124.dp)
                    .clip(CircleShape)
                    .background(glassNeutral.fillBrush())
                    .border(glassNeutral.borderWidth, glassNeutral.borderBrush(), CircleShape)
            )
            // Primary mail core
            Box(
                modifier = Modifier
                    .size(78.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Mail,
                    contentDescription = "Esperando invitación",
                    modifier = Modifier.size(34.dp),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Espera a la invitación",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 24.sp,
                    lineHeight = 30.sp
                ),
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Comparte tu hash con tu director para entrar automáticamente al grupo.",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                ),
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Footer matching `PÁGINA DE ESPERA 01`: hairline divider with "¿Eres director?"
 * and full-width solid primary CTA "Iniciar grupo".
 */
@Composable
fun WaitingStartGroupFooter(
    onStartGroupClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                thickness = RepertoireTheme.dimens.dividerThickness,
                color = colors.divider
            )
            Text(
                text = "¿Eres director?",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                thickness = RepertoireTheme.dimens.dividerThickness,
                color = colors.divider
            )
        }

        RepertoirePrimaryButton(
            text = "Iniciar grupo",
            onClick = onStartGroupClick
        )
    }
}
