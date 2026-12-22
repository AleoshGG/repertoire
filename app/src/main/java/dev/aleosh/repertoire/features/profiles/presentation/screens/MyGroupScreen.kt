package dev.aleosh.repertoire.features.profiles.presentation.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.features.home.presentation.components.HomeAdaptiveNavigationLayout
import dev.aleosh.repertoire.features.home.presentation.components.HomeNavigationItem
import dev.aleosh.repertoire.features.profiles.presentation.components.GroupMembersListCard
import dev.aleosh.repertoire.features.profiles.presentation.components.MyGroupTopBar
import dev.aleosh.repertoire.features.profiles.presentation.components.WhatsAppGroupHero
import dev.aleosh.repertoire.features.profiles.presentation.model.GroupProfile
import dev.aleosh.repertoire.features.profiles.presentation.model.ProfileMockData
import kotlinx.coroutines.launch

@Composable
fun MyGroupScreen(
    group: GroupProfile = ProfileMockData.defaultGroup,
    onNavigateHome: () -> Unit = {},
    onNavigateRepertoire: () -> Unit = {}
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    HomeAdaptiveNavigationLayout(
        selectedItem = HomeNavigationItem.Home,
        onItemSelected = { item ->
            when (item) {
                HomeNavigationItem.Home -> onNavigateHome()
                HomeNavigationItem.Repertoire -> onNavigateRepertoire()
                else -> Unit
            }
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    MyGroupTopBar(
                        onShareClick = {
                            val shareText = "Únete al grupo ${group.name} en Repertoire (código: ${group.inviteCode})"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(intent, "Compartir grupo"))
                            }.onFailure {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Código de grupo: ${group.inviteCode}")
                                }
                            }
                        }
                    )

                    WhatsAppGroupHero(
                        groupName = group.name,
                        memberCount = group.members.size
                    )

                    GroupMembersListCard(
                        admins = group.admins,
                        regularMembers = group.regularMembers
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
}

@Preview(name = "Mi grupo", showBackground = true, widthDp = 428, heightDp = 926)
@Composable
private fun MyGroupScreenPreview() {
    RepertoireTheme {
        MyGroupScreen()
    }
}
