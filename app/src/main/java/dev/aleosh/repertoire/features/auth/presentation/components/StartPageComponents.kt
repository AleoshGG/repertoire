package dev.aleosh.repertoire.features.auth.presentation.components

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
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.clearFocusOnKeyboardDismiss

@Composable
fun StartProfilePhotoPicker(
    initials: String,
    avatarUri: String?,
    onPickPhotoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GlassAvatarRing(
            initials = initials,
            avatarColor = colors.inputSurface,
            avatarUri = avatarUri,
            showCameraBadge = true,
            onClick = onPickPhotoClick
        )

        Text(
            text = "Cambiar foto de perfil",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = colors.textSecondary,
            modifier = Modifier
                .clip(RepertoireTheme.shapes.badge)
                .clickable(onClick = onPickPhotoClick)
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun UsernameInputField(
    username: String,
    onUsernameChange: (String) -> Unit,
    showError: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors
    val shapes = RepertoireTheme.shapes
    val dimens = RepertoireTheme.dimens
    val primaryColor = MaterialTheme.colorScheme.primary

    var isFocused by remember { mutableStateOf(false) }

    val borderColor by animateColorAsState(
        targetValue = when {
            showError -> MaterialTheme.colorScheme.error
            isFocused || username.isNotBlank() -> primaryColor
            else -> colors.borderStrong
        },
        animationSpec = tween(180),
        label = "username border"
    )

    val containerColor by animateColorAsState(
        targetValue = if (isFocused) colors.floatingMenuSurface else colors.inputSurface,
        animationSpec = tween(180),
        label = "username bg"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Nombre de usuario",
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(dimens.primaryButtonHeight)
                .clip(shapes.searchBar)
                .background(containerColor)
                .border(1.4.dp, borderColor, shapes.searchBar)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = null,
                modifier = Modifier.size(19.dp),
                tint = primaryColor
            )

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (username.isEmpty()) {
                    Text(
                        text = "Alexis Guzman",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textHint
                    )
                }
                BasicTextField(
                    value = username,
                    onValueChange = onUsernameChange,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clearFocusOnKeyboardDismiss()
                        .onFocusChanged { isFocused = it.isFocused },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Medium
                    ),
                    cursorBrush = SolidColor(primaryColor)
                )
            }
        }

        if (showError) {
            Text(
                text = "Ingresa un nombre de usuario de al menos 3 caracteres",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

/**
 * Quiet, read-only informative user hash line matching START 01 ("Tu ID: #7F3A-92C4").
 */
@Composable
fun InformativeUserHashRow(
    hash: String,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "Tu ID:",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textMuted
        )
        Text(
            text = hash,
            style = RepertoireTheme.typography.codeHash,
            color = colors.textSecondary
        )
    }
}
