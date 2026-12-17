package dev.aleosh.repertoire.features.songs.presentation.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireOutlinedTextField
import dev.aleosh.repertoire.core.ui.components.RepertoireSectionHeader
import dev.aleosh.repertoire.features.songs.presentation.components.AddSongWizardScaffold
import dev.aleosh.repertoire.features.songs.presentation.components.LiturgicalSectionCard
import dev.aleosh.repertoire.features.songs.presentation.components.MusicalKeySelectorRow
import dev.aleosh.repertoire.features.songs.presentation.components.SongCharacteristicsSection
import dev.aleosh.repertoire.features.songs.presentation.model.AutoSaveStatus
import dev.aleosh.repertoire.features.songs.presentation.model.SongDraftState

@Composable
fun AddSongScreen(
    draft: SongDraftState,
    autoSaveStatus: AutoSaveStatus,
    onDraftChange: (SongDraftState) -> Unit,
    onManualSaveClick: () -> Unit,
    onBackClick: () -> Unit,
    onWriteSongClick: () -> Unit,
    onStepSelected: (Int) -> Unit = {}
) {
    var showTitleError by rememberSaveable { mutableStateOf(false) }

    AddSongWizardScaffold(
        currentStep = 1,
        autoSaveStatus = autoSaveStatus,
        primaryActionText = "Continuar a Letra",
        onBackClick = onBackClick,
        onManualSaveClick = onManualSaveClick,
        onPrimaryActionClick = {
            if (draft.title.isBlank()) {
                showTitleError = true
            } else {
                onWriteSongClick()
            }
        },
        onStepSelected = { step ->
            if (draft.title.isBlank()) {
                showTitleError = true
            } else {
                onStepSelected(step)
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
            ) {
                RepertoireSectionHeader(
                    title = "Información del canto",
                    subtitle = "Define los datos básicos para clasificarlo y encontrarlo rápido"
                )
                RepertoireOutlinedTextField(
                    label = "Nombre del canto",
                    value = draft.title,
                    onValueChange = {
                        onDraftChange(draft.copy(title = it))
                        if (it.isNotBlank()) showTitleError = false
                    },
                    placeholder = "Ej. Jerusalén Ciudad Santa",
                    modifier = Modifier.padding(top = 20.dp)
                )
                if (showTitleError) {
                    Text(
                        text = "Ingresa un nombre para el canto antes de continuar",
                        modifier = Modifier.padding(top = 6.dp),
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }
                MusicalKeySelectorRow(
                    selectedKey = draft.musicalKey,
                    onKeySelected = { onDraftChange(draft.copy(musicalKey = it)) },
                    modifier = Modifier.padding(top = 20.dp)
                )
                LiturgicalSectionCard(
                    draft = draft,
                    onDraftChange = onDraftChange,
                    modifier = Modifier.padding(top = 20.dp)
                )
                SongCharacteristicsSection(
                    draft = draft,
                    onDraftChange = onDraftChange,
                    modifier = Modifier.padding(top = 24.dp, bottom = 12.dp)
                )
            }
        }
    }
}

@Preview(name = "Añadir canto - Paso 1", showBackground = true, widthDp = 412, heightDp = 900)
@Composable
private fun AddSongScreenPreview() {
    RepertoireTheme {
        AddSongScreen(
            draft = SongDraftState(),
            autoSaveStatus = AutoSaveStatus.Saved,
            onDraftChange = {},
            onManualSaveClick = {},
            onBackClick = {},
            onWriteSongClick = {}
        )
    }
}
