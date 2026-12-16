package dev.aleosh.repertoire.features.songs.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireBackTopBar
import dev.aleosh.repertoire.core.ui.components.RepertoireOutlinedTextField
import dev.aleosh.repertoire.core.ui.components.RepertoireSectionHeader
import dev.aleosh.repertoire.features.home.presentation.components.HomeAdaptiveNavigationLayout
import dev.aleosh.repertoire.features.home.presentation.components.HomeNavigationItem
import dev.aleosh.repertoire.features.songs.presentation.components.LiturgicalCharacteristicsSection
import dev.aleosh.repertoire.features.songs.presentation.components.OtherCharacteristicsSection
import dev.aleosh.repertoire.features.songs.presentation.components.WriteSongActionButton
import dev.aleosh.repertoire.features.songs.presentation.model.SongDraftState

@Composable
fun AddSongScreen(
    draft: SongDraftState,
    onDraftChange: (SongDraftState) -> Unit,
    onBackClick: () -> Unit,
    onWriteSongClick: () -> Unit,
    onNavigateHome: () -> Unit
) {
    var selectedNavItem by rememberSaveable { mutableStateOf(HomeNavigationItem.Home) }

    HomeAdaptiveNavigationLayout(
        selectedItem = selectedNavItem,
        onItemSelected = { item ->
            selectedNavItem = item
            if (item == HomeNavigationItem.Home) {
                onNavigateHome()
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
            ) {
                RepertoireBackTopBar(
                    title = "Añadir canto nuevo",
                    onBackClick = onBackClick
                )
                RepertoireSectionHeader(
                    title = "Información del canto",
                    subtitle = "Llena toda la información para registrar el canto",
                    modifier = Modifier.padding(top = 18.dp)
                )
                RepertoireOutlinedTextField(
                    label = "Nombre del canto",
                    value = draft.title,
                    onValueChange = { onDraftChange(draft.copy(title = it)) },
                    placeholder = "Ej. Jerusalén Ciudad Santa",
                    modifier = Modifier.padding(top = 24.dp)
                )
                LiturgicalCharacteristicsSection(
                    draft = draft,
                    onDraftChange = onDraftChange,
                    modifier = Modifier.padding(top = 24.dp)
                )
                OtherCharacteristicsSection(
                    draft = draft,
                    onDraftChange = onDraftChange,
                    modifier = Modifier.padding(top = 24.dp)
                )
                WriteSongActionButton(
                    onClick = onWriteSongClick,
                    modifier = Modifier.padding(top = 28.dp, bottom = 8.dp)
                )
            }
        }
    }
}

@Preview(name = "Añadir canto", showBackground = true, widthDp = 428, heightDp = 1020)
@Composable
private fun AddSongScreenPreview() {
    RepertoireTheme {
        AddSongScreen(
            draft = SongDraftState(),
            onDraftChange = {},
            onBackClick = {},
            onWriteSongClick = {},
            onNavigateHome = {}
        )
    }
}
