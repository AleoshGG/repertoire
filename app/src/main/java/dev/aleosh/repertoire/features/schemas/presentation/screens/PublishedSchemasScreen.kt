package dev.aleosh.repertoire.features.schemas.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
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
import dev.aleosh.repertoire.core.theme.RepertoireBackgroundBox
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireBackTopBar
import dev.aleosh.repertoire.core.ui.components.RepertoireFlatSearchBar
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassIconButton
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassSegmentedTabs
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassVariant
import dev.aleosh.repertoire.features.schemas.presentation.components.DeleteSchemaConfirmDialog
import dev.aleosh.repertoire.features.schemas.presentation.components.PublishedSchemasListSection
import dev.aleosh.repertoire.features.schemas.presentation.model.PublishedSchemaItem
import dev.aleosh.repertoire.features.schemas.presentation.model.SchemaFilter
import dev.aleosh.repertoire.features.schemas.presentation.model.SchemaMockData

@Composable
fun PublishedSchemasScreen(
    schemas: List<PublishedSchemaItem>,
    onBackClick: () -> Unit,
    onCreateSchemaClick: () -> Unit = {},
    onOpenSchemaClick: (PublishedSchemaItem) -> Unit,
    onEditSchemaClick: (PublishedSchemaItem) -> Unit,
    onDeleteSchemaConfirm: (String) -> Unit,
    initialFilter: SchemaFilter = SchemaFilter.All
) {
    val dimens = RepertoireTheme.dimens
    var selectedFilter by rememberSaveable(initialFilter) { mutableStateOf(initialFilter) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var pendingDeleteSchema by remember { mutableStateOf<PublishedSchemaItem?>(null) }

    val filteredSchemas = remember(schemas, selectedFilter, searchQuery) {
        val byFilter = when (selectedFilter) {
            SchemaFilter.All -> schemas
            SchemaFilter.Recent -> schemas.filter { it.isRecent }
            SchemaFilter.ToRehearse -> schemas.filter { it.needsRehearsal }
        }
        if (searchQuery.isBlank()) {
            byFilter
        } else {
            byFilter.filter { schema ->
                schema.name.contains(searchQuery, ignoreCase = true) ||
                    schema.templateName.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    pendingDeleteSchema?.let { schemaToDelete ->
        DeleteSchemaConfirmDialog(
            schemaName = schemaToDelete.name,
            onDismiss = { pendingDeleteSchema = null },
            onConfirmDelete = {
                pendingDeleteSchema = null
                onDeleteSchemaConfirm(schemaToDelete.id)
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
                .padding(horizontal = dimens.screenHorizontal, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = dimens.contentMaxWidth)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                RepertoireBackTopBar(
                    title = "Esquemas",
                    onBackClick = onBackClick,
                    trailingAction = {
                        RepertoireGlassIconButton(
                            icon = Icons.Rounded.Add,
                            contentDescription = "Publicar nuevo esquema",
                            onClick = onCreateSchemaClick,
                            variant = RepertoireGlassVariant.PrimaryPill
                        )
                    }
                )

                RepertoireFlatSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "Buscar esquema por nombre",
                    onVoiceSearchClick = {}
                )

                RepertoireGlassSegmentedTabs(
                    options = SchemaFilter.entries,
                    selectedOption = selectedFilter,
                    labelForOption = { it.label },
                    onOptionSelected = { selectedFilter = it },
                    height = 46.dp
                )

                PublishedSchemasListSection(
                    schemas = filteredSchemas,
                    selectedFilter = selectedFilter,
                    searchQuery = searchQuery,
                    onOpenSchemaClick = onOpenSchemaClick,
                    onEditSchemaClick = onEditSchemaClick,
                    onDeleteSchemaClick = { schema -> pendingDeleteSchema = schema }
                )
            }
        }
    }
}

@Preview(name = "ESQUEMAS PUBLICADOS 01", showBackground = true, widthDp = 430, heightDp = 932)
@Composable
private fun PublishedSchemasScreenPreview() {
    RepertoireTheme {
        PublishedSchemasScreen(
            schemas = SchemaMockData.publishedSchemas,
            onBackClick = {},
            onOpenSchemaClick = {},
            onEditSchemaClick = {},
            onDeleteSchemaConfirm = {}
        )
    }
}
