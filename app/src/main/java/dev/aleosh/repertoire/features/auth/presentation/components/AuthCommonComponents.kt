package dev.aleosh.repertoire.features.auth.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhotoCamera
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import dev.aleosh.repertoire.core.theme.RepertoireBackgroundBox
import dev.aleosh.repertoire.core.theme.RepertoireTheme

/**
 * Shared scaffold for the initial auth screens (SWITCH ACCOUNT 01 & START 01).
 * Applies the standard nocturnal glow backdrop, centered brand emblem, responsive
 * scrollable body, and fixed bottom primary CTA.
 */
@Composable
fun AuthScreenScaffold(
    primaryActionText: String,
    onPrimaryActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    overlayContent: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    val dimens = RepertoireTheme.dimens

    RepertoireBackgroundBox(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    CenteredBrandEmblem()

                    Spacer(modifier = Modifier.height(20.dp))

                    content()

                    Spacer(modifier = Modifier.height(20.dp))
                }

                AuthPrimaryActionButton(
                    text = primaryActionText,
                    onClick = onPrimaryActionClick,
                    modifier = Modifier.padding(top = dimens.itemGap)
                )
            }
        }

        overlayContent()
    }
}

@Composable
fun CenteredBrandEmblem(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.MusicNote,
                contentDescription = "Repertoire",
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@Composable
fun AccountAvatarCircle(
    initials: String,
    avatarColor: Color,
    avatarUri: String? = null,
    size: Dp = 44.dp,
    borderColor: Color = RepertoireTheme.colors.borderSubtle,
    borderWidth: Dp = RepertoireTheme.dimens.borderThin,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(avatarColor)
            .border(borderWidth, borderColor, CircleShape),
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
                color = RepertoireTheme.colors.textPrimary,
                fontSize = (size.value * 0.32f).sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Frosted glass ring avatar matching START 01 and SWITCH ACCOUNT 01 (132dp outer ring,
 * 112dp inner avatar, optional primary-glass camera badge).
 */
@Composable
fun GlassAvatarRing(
    initials: String,
    avatarColor: Color,
    avatarUri: String? = null,
    showCameraBadge: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val glassNeutral = RepertoireTheme.glass.neutral
    val glassPrimary = RepertoireTheme.glass.primaryPill
    val colors = RepertoireTheme.colors

    val interactionModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(132.dp)
            .then(interactionModifier),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(132.dp)
                .clip(CircleShape)
                .background(glassNeutral.fillBrush())
                .border(glassNeutral.borderWidth, glassNeutral.borderBrush(), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            AccountAvatarCircle(
                initials = initials,
                avatarColor = avatarColor,
                avatarUri = avatarUri,
                size = 112.dp,
                borderColor = colors.backgroundBase.copy(alpha = 0.65f),
                borderWidth = 2.dp
            )
        }

        if (showCameraBadge) {
            val sheen = glassPrimary.sheenBrush()
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(glassPrimary.fillBrush())
                    .then(if (sheen != null) Modifier.background(sheen) else Modifier)
                    .border(glassPrimary.borderWidth, glassPrimary.borderBrush(), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PhotoCamera,
                    contentDescription = "Cambiar foto de perfil",
                    modifier = Modifier.size(17.dp),
                    tint = glassPrimary.contentColor
                )
            }
        }
    }
}

@Composable
fun AuthPrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = RepertoireTheme.dimens
    val shapes = RepertoireTheme.shapes

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(dimens.primaryButtonHeight),
        shape = shapes.primaryButton,
        color = MaterialTheme.colorScheme.primary
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}
