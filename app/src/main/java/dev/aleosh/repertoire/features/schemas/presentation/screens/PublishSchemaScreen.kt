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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import dev.aleosh.repertoire.features.schemas.presentation.components.MusicalPublishingOverlay
import dev.aleosh.repertoire.features.schemas.presentation.components.OrderedSongsSection
import dev.aleosh.repertoire.features.schemas.presentation.components.PublishSchemaButton
import dev.aleosh.repertoire.features.schemas.presentation.components.SchemaTemplateSelectorRow
import dev.aleosh.repertoire.features.schemas.presentation.model.SchemaMockData
import dev.aleosh.repertoire.features.schemas.presentation.model.SchemaSongSlot

@Composable
fun PublishSchemaScreen(
    selectedTemplateName: String,
    slots: List<SchemaSongSlot>,
    onTemplateSelected: (String) -> Unit,
    onAddSlotClick: () -> Unit,
    onBackClick: () -> Unit,
    onSlotClick: (slotIndex: Int) -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateRepertoire: () -> Unit = {}
) {
    var selectedNavItem by rememberSaveable { mutableStateOf(HomeNavigationItem.Home) }
    var isPublishing by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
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
                        onTemplateSelected = onTemplateSelected,
                        onAddSlotClick = onAddSlotClick,
                        modifier = Modifier.padding(top = 18.dp)
                    )
                    OrderedSongsSection(
                        title = "Selecciona cada uno de los cantos",
                        songs = slots,
                        onSongClick = { slot ->
                            val index = slots.indexOfFirst { it.id == slot.id }.coerceAtLeast(0)
                            onSlotClick(index)
                        },
                        modifier = Modifier.padding(top = 28.dp)
                    )
                    PublishSchemaButton(
                        onClick = { isPublishing = true },
                        modifier = Modifier.padding(top = 32.dp, bottom = 8.dp)
                    )
                }
            }
        }

        if (isPublishing) {
            MusicalPublishingOverlay(
                onPublishFinished = {
                    isPublishing = false
                    onNavigateHome()
                }
            )
        }
    }
}

@Preview(name = "Publicar esquema", showBackground = true, widthDp = 428, heightDp = 926)
@Composable
private fun PublishSchemaScreenPreview() {
    RepertoireTheme {
        PublishSchemaScreen(
            selectedTemplateName = SchemaMockData.templates.first().name,
            slots = SchemaMockData.templates.first().slots,
            onTemplateSelected = {},
            onAddSlotClick = {},
            onBackClick = {},
            onSlotClick = {},
            onNavigateHome = {}
        )
    }
}
