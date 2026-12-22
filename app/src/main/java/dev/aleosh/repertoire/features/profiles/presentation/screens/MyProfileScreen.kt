package dev.aleosh.repertoire.features.profiles.presentation.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireBackgroundBox
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireBackTopBar
import dev.aleosh.repertoire.core.ui.components.RepertoirePrimaryButton
import dev.aleosh.repertoire.features.auth.presentation.components.InformativeUserHashRow
import dev.aleosh.repertoire.features.auth.presentation.components.StartProfilePhotoPicker
import dev.aleosh.repertoire.features.auth.presentation.components.UsernameInputField
import dev.aleosh.repertoire.features.auth.presentation.model.AuthHelpers

@Composable
fun MyProfileScreen(
    initialNickname: String = "Alexis Guzmán",
    userHash: String = "#7F3A-92C4",
    initialAvatarUri: String? = null,
    onBackClick: () -> Unit = {},
    onSaveChangesClick: (nickname: String, avatarUri: String?) -> Unit = { _, _ -> },
    onSwitchAccountClick: () -> Unit = {}
) {
    val colors = RepertoireTheme.colors
    var nickname by rememberSaveable(initialNickname) { mutableStateOf(initialNickname) }
    var avatarUri by rememberSaveable(initialAvatarUri) { mutableStateOf(initialAvatarUri) }
    var showError by rememberSaveable { mutableStateOf(false) }

    val initials = AuthHelpers.initialsFromNickname(nickname)

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            avatarUri = uri.toString()
        }
    }

    val isCompactPhone = LocalConfiguration.current.screenWidthDp < 600
    val footerPadding = if (isCompactPhone) 16.dp else 28.dp

    RepertoireBackgroundBox(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
            ) {
                RepertoireBackTopBar(
                    title = "Mi perfil",
                    onBackClick = onBackClick,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Spacer(modifier = Modifier.height(20.dp))

                    StartProfilePhotoPicker(
                        initials = initials,
                        avatarUri = avatarUri,
                        onPickPhotoClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(40.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        UsernameInputField(
                            username = nickname,
                            onUsernameChange = {
                                nickname = it
                                if (showError && it.trim().length >= 3) {
                                    showError = false
                                }
                            },
                            showError = showError
                        )

                        InformativeUserHashRow(hash = userHash)
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = footerPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    RepertoirePrimaryButton(
                        text = "Guardar cambios",
                        onClick = {
                            val trimmed = nickname.trim()
                            if (trimmed.length < 3) {
                                showError = true
                            } else {
                                onSaveChangesClick(trimmed, avatarUri)
                            }
                        }
                    )

                    Text(
                        text = "Cambiar de cuenta",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Medium,
                            textDecoration = TextDecoration.Underline
                        ),
                        color = colors.textPrimary,
                        modifier = Modifier
                            .clip(RepertoireTheme.shapes.badge)
                            .clickable(onClick = onSwitchAccountClick)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Preview(name = "MI PERFIL 01", showBackground = true, widthDp = 430, heightDp = 932)
@Composable
private fun MyProfileScreenPreview() {
    RepertoireTheme {
        MyProfileScreen()
    }
}
