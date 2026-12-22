package dev.aleosh.repertoire.features.auth.presentation.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.features.auth.presentation.components.AuthScreenScaffold
import dev.aleosh.repertoire.features.auth.presentation.components.InformativeUserHashRow
import dev.aleosh.repertoire.features.auth.presentation.components.StartProfilePhotoPicker
import dev.aleosh.repertoire.features.auth.presentation.components.UsernameInputField
import dev.aleosh.repertoire.features.auth.presentation.model.AuthHelpers

@Composable
fun StartPageScreen(
    initialNickname: String = "Alexis Guzman",
    onContinueClick: (nickname: String, hash: String, avatarUri: String?) -> Unit = { _, _, _ -> }
) {
    var nickname by rememberSaveable { mutableStateOf(initialNickname) }
    var avatarUri by rememberSaveable { mutableStateOf<String?>(null) }
    var showNicknameError by rememberSaveable { mutableStateOf(false) }

    val assignedHash = remember(nickname) {
        AuthHelpers.generateHashFromSeed(nickname.ifBlank { "Alexis Guzman" })
    }
    val initials = remember(nickname) {
        AuthHelpers.initialsFromNickname(nickname)
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            avatarUri = uri.toString()
        }
    }

    AuthScreenScaffold(
        primaryActionText = "Continuar",
        onPrimaryActionClick = {
            val trimmed = nickname.trim()
            if (trimmed.length < 3) {
                showNicknameError = true
            } else {
                onContinueClick(trimmed, assignedHash, avatarUri)
            }
        }
    ) {
        StartProfilePhotoPicker(
            initials = initials,
            avatarUri = avatarUri,
            onPickPhotoClick = {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            }
        )

        Spacer(modifier = Modifier.height(32.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            UsernameInputField(
                username = nickname,
                onUsernameChange = {
                    nickname = it
                    if (it.trim().length >= 3) showNicknameError = false
                },
                showError = showNicknameError
            )

            InformativeUserHashRow(hash = assignedHash)
        }
    }
}

@Preview(name = "START 01", showBackground = true, widthDp = 430, heightDp = 932)
@Composable
private fun StartPageScreenPreview() {
    RepertoireTheme {
        StartPageScreen()
    }
}
