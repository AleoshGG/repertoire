package dev.aleosh.repertoire.features.schemas.presentation.screens

import androidx.compose.foundation.background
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireBackTopBar
import dev.aleosh.repertoire.core.ui.components.RepertoireSectionHeader
import dev.aleosh.repertoire.features.home.presentation.components.HomeAdaptiveNavigationLayout
import dev.aleosh.repertoire.features.home.presentation.components.HomeNavigationItem
import dev.aleosh.repertoire.features.schemas.presentation.components.OrderedSongsSection
import dev.aleosh.repertoire.features.schemas.presentation.components.PublishSchemaButton
import dev.aleosh.repertoire.features.schemas.presentation.components.SchemaTemplateSelectorRow
import dev.aleosh.repertoire.features.schemas.presentation.model.SchemaMockData
import dev.aleosh.repertoire.features.schemas.presentation.model.SchemaSongSlot
import kotlinx.coroutines.launch

@Composable
fun PublishSchemaScreen(
    onBackClick: () -> Unit,
    onSlotClick: (slotId: String, slotTitle: String) -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateRepertoire: () -> Unit = {},
    selectedSongResult: Pair<String, String>? = null,
    onSongResultConsumed: () -> Unit = {}
) {
    var selectedNavItem by rememberSaveable { mutableStateOf(HomeNavigationItem.Home) }
    var selectedTemplateName by rememberSaveable {
        mutableStateOf(SchemaMockData.templates.first().name)
    }
    var slots by remember {
        mutableStateOf(SchemaMockData.templates.first().slots)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(selectedSongResult) {
        if (selectedSongResult != null) {
            val (slotId, chosenSongTitle) = selectedSongResult
            slots = slots.map { slot ->
                if (slot.id == slotId) slot.copy(songTitle = chosenSongTitle) else slot
            }
            onSongResultConsumed()
        }
    }

    HomeAdaptiveNavigationLayout(
        selectedItem = selectedNavItem,
        onItemSelected = { item ->
            when (item) {
                HomeNavigationItem.Home -> onNavigateHome()
                HomeNavigationItem.Repertoire -> onNavigateRepertoire()
                else -> selectedNavItem = item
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
                    .padding(horizontal = 32.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                ) {
                    RepertoireBackTopBar(
                        title = "Publicar esquema",
                        onBackClick = onBackClick
                    )
                    RepertoireSectionHeader(
                        title = "Publica un esquema de canto",
                        subtitle = "Busca cantos y agrégalos a un esquema",
                        modifier = Modifier.padding(top = 18.dp)
                    )
                    SchemaTemplateSelectorRow(
                        selectedTemplateName = selectedTemplateName,
                        templateNames = SchemaMockData.templates.map { it.name },
                        onTemplateSelected = { name ->
                            selectedTemplateName = name
                            val template = SchemaMockData.templates.firstOrNull { it.name == name }
                            if (template != null) {
                                slots = template.slots
                            }
                        },
                        onAddSlotClick = {
                            val nextIndex = slots.size + 1
                            slots = slots + SchemaSongSlot(
                                id = "extra_$nextIndex",
                                momentTitle = "Canto adicional $nextIndex",
                                songTitle = "Seleccionar canto",
                                presentationIndex = 0
                            )
                        },
                        modifier = Modifier.padding(top = 18.dp)
                    )
                    OrderedSongsSection(
                        title = "Selecciona cada uno de los cantos",
                        songs = slots,
                        onSongClick = { slot -> onSlotClick(slot.id, slot.momentTitle) },
                        modifier = Modifier.padding(top = 28.dp)
                    )
                    PublishSchemaButton(
                        onClick = {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(
                                    "Esquema \"$selectedTemplateName\" publicado"
                                )
                            }
                        },
                        modifier = Modifier.padding(top = 32.dp, bottom = 8.dp)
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

@Preview(name = "Publicar esquema", showBackground = true, widthDp = 428, heightDp = 926)
@Composable
private fun PublishSchemaScreenPreview() {
    RepertoireTheme {
        PublishSchemaScreen(
            onBackClick = {},
            onSlotClick = { _, _ -> },
            onNavigateHome = {}
        )
    }
}
