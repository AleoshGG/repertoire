package dev.aleosh.repertoire.features.profiles.presentation.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireBackgroundBox
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireBackTopBar
import dev.aleosh.repertoire.features.profiles.presentation.components.GroupHeroHeader
import dev.aleosh.repertoire.features.profiles.presentation.components.GroupMembersListCard
import dev.aleosh.repertoire.features.profiles.presentation.components.RemoveMemberConfirmationDialog
import dev.aleosh.repertoire.features.profiles.presentation.model.GroupMember
import dev.aleosh.repertoire.features.profiles.presentation.model.GroupProfile
import dev.aleosh.repertoire.features.profiles.presentation.model.ProfileMockData
import kotlinx.coroutines.launch

@Composable
fun MyGroupScreen(
    group: GroupProfile = ProfileMockData.defaultGroup,
    onBackClick: () -> Unit = {},
    onGroupPhotoSelected: (String) -> Unit = {},
    onToggleAdmin: (GroupMember) -> Unit = {},
    onRemoveMember: (GroupMember) -> Unit = {}
) {
    val dimens = RepertoireTheme.dimens
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var memberPendingRemoval by remember { mutableStateOf<GroupMember?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onGroupPhotoSelected(uri.toString())
        }
    }

    memberPendingRemoval?.let { target ->
        RemoveMemberConfirmationDialog(
            memberName = target.name,
            onDismiss = { memberPendingRemoval = null },
            onConfirmRemove = {
                memberPendingRemoval = null
                onRemoveMember(target)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("${target.name} fue eliminado del grupo")
                }
            }
        )
    }

    RepertoireBackgroundBox(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimens.screenHorizontal, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = dimens.contentMaxWidth)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                RepertoireBackTopBar(
                    title = "Mi grupo",
                    onBackClick = onBackClick
                )

                GroupHeroHeader(
                    groupName = group.name,
                    memberCount = group.members.size,
                    avatarUri = group.avatarUri,
                    onPickPhotoClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onInviteClick = {
                        val shareText = "Únete al grupo ${group.name} en Repertoire (código: ${group.inviteCode})"
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(intent, "Invitar integrante"))
                        }.onFailure {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Código de invitación: ${group.inviteCode}")
                            }
                        }
                    }
                )

                GroupMembersListCard(
                    admins = group.admins,
                    regularMembers = group.regularMembers,
                    onToggleAdminClick = { member ->
                        onToggleAdmin(member)
                        coroutineScope.launch {
                            val message = if (member.isAdmin) {
                                "${member.name} ahora es integrante"
                            } else {
                                "${member.name} ahora es administrador"
                            }
                            snackbarHostState.showSnackbar(message)
                        }
                    },
                    onRemoveMemberClick = { member ->
                        memberPendingRemoval = member
                    }
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }
}

@Preview(name = "MI GRUPO 01", showBackground = true, widthDp = 430, heightDp = 932)
@Composable
private fun MyGroupScreenPreview() {
    RepertoireTheme {
        MyGroupScreen()
    }
}
