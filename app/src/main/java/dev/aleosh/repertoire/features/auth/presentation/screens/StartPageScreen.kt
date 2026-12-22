package dev.aleosh.repertoire.features.auth.presentation.screens

import android.content.ClipData
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.features.auth.presentation.components.AuthPrimaryActionButton
import dev.aleosh.repertoire.features.auth.presentation.components.CenteredBrandEmblem
import dev.aleosh.repertoire.features.auth.presentation.components.CompactHashPill
import dev.aleosh.repertoire.features.auth.presentation.components.ProfilePhotoPicker
import dev.aleosh.repertoire.features.auth.presentation.components.UsernameInputField
import dev.aleosh.repertoire.features.auth.presentation.model.AuthHelpers
import kotlinx.coroutines.launch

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

    val clipboard = LocalClipboard.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp, vertical = 24.dp),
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
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    CenteredBrandEmblem()

                    Spacer(modifier = Modifier.height(24.dp))

                    ProfilePhotoPicker(
                        initials = initials,
                        avatarUri = avatarUri,
                        onPickPhotoClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        UsernameInputField(
                            username = nickname,
                            onUsernameChange = {
                                nickname = it
                                if (it.trim().length >= 3) showNicknameError = false
                            },
                            showError = showNicknameError
                        )

                        CompactHashPill(
                            hash = assignedHash,
                            onClick = {
                                coroutineScope.launch {
                                    clipboard.setClipEntry(
                                        ClipEntry(ClipData.newPlainText("Hash", assignedHash))
                                    )
                                    snackbarHostState.showSnackbar("Hash copiado: $assignedHash")
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }

                AuthPrimaryActionButton(
                    text = "Continuar",
                    onClick = {
                        val trimmed = nickname.trim()
                        if (trimmed.length < 3) {
                            showNicknameError = true
                        } else {
                            onContinueClick(trimmed, assignedHash, avatarUri)
                        }
                    },
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 80.dp, start = 16.dp, end = 16.dp)
        )
    }
}

@Preview(name = "StartPage", showBackground = true, widthDp = 428, heightDp = 926)
@Composable
private fun StartPageScreenPreview() {
    RepertoireTheme {
        StartPageScreen()
    }
}
