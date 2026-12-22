package dev.aleosh.repertoire.features.home.presentation.screens

import android.content.ClipData
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.features.home.presentation.components.WaitingInvitationHero
import dev.aleosh.repertoire.features.home.presentation.components.WaitingStartGroupFooter
import dev.aleosh.repertoire.features.home.presentation.components.WaitingUserIdentityCard
import kotlinx.coroutines.launch

@Composable
fun WaitingInvitationScreen(
    nickname: String = "AlexisGuzman",
    hash: String = "#7F3A-92C4",
    initials: String = "AG",
    avatarUri: String? = null,
    onStartGroupClick: () -> Unit = {}
) {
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
                .padding(horizontal = 28.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                WaitingUserIdentityCard(
                    nickname = nickname,
                    hash = hash,
                    initials = initials,
                    avatarUri = avatarUri,
                    onCopyHashClick = {
                        coroutineScope.launch {
                            clipboard.setClipEntry(
                                ClipEntry(ClipData.newPlainText("Hash", hash))
                            )
                            snackbarHostState.showSnackbar("Hash copiado: $hash")
                        }
                    }
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.padding(top = 16.dp))
                    WaitingInvitationHero()
                    Spacer(modifier = Modifier.padding(bottom = 16.dp))
                }

                WaitingStartGroupFooter(
                    onStartGroupClick = onStartGroupClick
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 96.dp, start = 16.dp, end = 16.dp)
        )
    }
}

@Preview(name = "Página de espera", showBackground = true, widthDp = 428, heightDp = 926)
@Composable
private fun WaitingInvitationScreenPreview() {
    RepertoireTheme {
        WaitingInvitationScreen()
    }
}
