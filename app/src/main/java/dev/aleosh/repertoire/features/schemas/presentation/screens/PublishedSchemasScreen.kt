package dev.aleosh.repertoire.features.schemas.presentation.screens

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
import dev.aleosh.repertoire.features.schemas.presentation.components.DeleteSchemaConfirmDialog
import dev.aleosh.repertoire.features.schemas.presentation.components.PublishedSchemasFilterSegmentedControl
import dev.aleosh.repertoire.features.schemas.presentation.components.PublishedSchemasListSection
import dev.aleosh.repertoire.features.schemas.presentation.components.PublishedSchemasSearchBar
import dev.aleosh.repertoire.features.schemas.presentation.model.PublishedSchemaItem
import dev.aleosh.repertoire.features.schemas.presentation.model.SchemaFilter
import dev.aleosh.repertoire.features.schemas.presentation.model.SchemaMockData

@Composable
fun PublishedSchemasScreen(
    schemas: List<PublishedSchemaItem>,
    onBackClick: () -> Unit,
    onOpenSchemaClick: (PublishedSchemaItem) -> Unit,
    onEditSchemaClick: (PublishedSchemaItem) -> Unit,
    onDeleteSchemaConfirm: (String) -> Unit,
    onNavigateHome: () -> Unit,
    initialFilter: SchemaFilter = SchemaFilter.All,
    onNavigateRepertoire: () -> Unit = {}
) {
    var selectedNavItem by rememberSaveable { mutableStateOf(HomeNavigationItem.Home) }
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
                    title = "Esquemas",
                    onBackClick = onBackClick
                )
                RepertoireSectionHeader(
                    title = "Esquemas publicados",
                    subtitle = "Consulta, edita o elimina los esquemas guardados",
                    modifier = Modifier.padding(top = 18.dp)
                )
                PublishedSchemasSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onVoiceSearchClick = {},
                    modifier = Modifier.padding(top = 18.dp)
                )
                PublishedSchemasFilterSegmentedControl(
                    selectedFilter = selectedFilter,
                    onFilterSelected = { selectedFilter = it },
                    modifier = Modifier.padding(top = 16.dp)
                )
                PublishedSchemasListSection(
                    schemas = filteredSchemas,
                    selectedFilter = selectedFilter,
                    searchQuery = searchQuery,
                    onOpenSchemaClick = onOpenSchemaClick,
                    onEditSchemaClick = onEditSchemaClick,
                    onDeleteSchemaClick = { schema -> pendingDeleteSchema = schema },
                    modifier = Modifier.padding(top = 22.dp)
                )
            }
        }
    }
}

@Preview(name = "Esquemas publicados", showBackground = true, widthDp = 428, heightDp = 926)
@Composable
private fun PublishedSchemasScreenPreview() {
    RepertoireTheme {
        PublishedSchemasScreen(
            schemas = SchemaMockData.publishedSchemas,
            onBackClick = {},
            onOpenSchemaClick = {},
            onEditSchemaClick = {},
            onDeleteSchemaConfirm = {},
            onNavigateHome = {}
        )
    }
}
