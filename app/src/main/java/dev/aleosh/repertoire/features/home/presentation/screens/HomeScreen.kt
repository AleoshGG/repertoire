package dev.aleosh.repertoire.features.home.presentation.screens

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
import dev.aleosh.repertoire.features.home.presentation.components.HomeAdaptiveNavigationLayout
import dev.aleosh.repertoire.features.home.presentation.components.HomeDirectorSection
import dev.aleosh.repertoire.features.home.presentation.components.HomeHeader
import dev.aleosh.repertoire.features.home.presentation.components.HomeNavigationItem
import dev.aleosh.repertoire.features.home.presentation.components.HomeRehearsalSection
import dev.aleosh.repertoire.features.home.presentation.components.HomeSearchBar
import dev.aleosh.repertoire.features.home.presentation.components.HomeSongSchemesSection
import dev.aleosh.repertoire.features.home.presentation.components.HomeWeeklySchemeButton

@Composable
fun HomeScreen(
    userName: String = "Alexis",
    avatarUri: String? = null,
    isDirector: Boolean = true,
    pendingRehearsalCount: Int = 3,
    onSwitchAccountClick: () -> Unit = {},
    onMyGroupClick: () -> Unit = {},
    onStartPageClick: () -> Unit = {},
    onWaitingInvitationClick: () -> Unit = {},
    onWeeklySchemaClick: (String) -> Unit = {},
    onPublishSchemaClick: () -> Unit = {},
    onPublishedSchemasClick: () -> Unit = {},
    onRehearsalSchemasClick: () -> Unit = {},
    onAddSongClick: () -> Unit = {},
    onRepertoireClick: () -> Unit = {}
) {
    var selectedItem by rememberSaveable {
        mutableStateOf(HomeNavigationItem.Home)
    }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val searchResults = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            emptyList()
        } else {
            HomeSearchOptions.filter { option ->
                option.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    HomeAdaptiveNavigationLayout(
        selectedItem = selectedItem,
        onItemSelected = { item ->
            if (item == HomeNavigationItem.Repertoire) {
                onRepertoireClick()
            } else {
                selectedItem = item
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            HomeHeader(
                userName = userName,
                avatarUrl = avatarUri,
                onProfileClick = onSwitchAccountClick,
                onSettingsClick = onMyGroupClick
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 32.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HomeSearchBar(
                    query = searchQuery,
                    results = searchResults,
                    onQueryChange = { searchQuery = it },
                    onResultClick = { option ->
                        searchQuery = ""
                        when (option) {
                            "Esquema semanal" -> onWeeklySchemaClick("Esquema Semanal")
                            "Añadir canto" -> onAddSongClick()
                            "Publicar esquema" -> onPublishSchemaClick()
                            "Esquemas" -> onPublishedSchemasClick()
                            "Esquemas de ensayo" -> onRehearsalSchemasClick()
                            "Mi grupo" -> onMyGroupClick()
                            "Cambiar de cuenta" -> onSwitchAccountClick()
                            "Crear perfil" -> onStartPageClick()
                            "Página de espera" -> onWaitingInvitationClick()
                            "Adviento", "Navidad", "Difunto" ->
                                onWeeklySchemaClick("Esquema de $option")
                        }
                    },
                    onVoiceSearchClick = {},
                    modifier = Modifier.homeContentWidth()
                )
                HomeWeeklySchemeButton(
                    onClick = { onWeeklySchemaClick("Esquema Semanal") },
                    modifier = Modifier
                        .homeContentWidth()
                        .padding(top = 18.dp)
                )
                if (isDirector) {
                    HomeDirectorSection(
                        onAddSongClick = onAddSongClick,
                        onFirstOptionClick = onPublishSchemaClick,
                        onSecondOptionClick = onPublishedSchemasClick,
                        modifier = Modifier
                            .homeContentWidth()
                            .padding(top = 32.dp)
                    )
                }
                HomeRehearsalSection(
                    pendingCount = pendingRehearsalCount,
                    onStartRehearsalClick = onRehearsalSchemasClick,
                    modifier = Modifier
                        .homeContentWidth()
                        .padding(top = 32.dp)
                )
                HomeSongSchemesSection(
                    onSchemeClick = { scheme -> onWeeklySchemaClick("Esquema de $scheme") },
                    onSeeAllClick = onPublishedSchemasClick,
                    modifier = Modifier
                        .homeContentWidth()
                        .padding(top = 32.dp)
                )
            }
        }
    }
}

private fun Modifier.homeContentWidth(): Modifier =
    widthIn(max = 600.dp).fillMaxWidth()

private val HomeSearchOptions = listOf(
    "Esquema semanal",
    "Esquemas de ensayo",
    "Añadir canto",
    "Publicar esquema",
    "Esquemas",
    "Mi grupo",
    "Cambiar de cuenta",
    "Crear perfil",
    "Página de espera",
    "Adviento",
    "Navidad",
    "Difunto"
)

@Preview(name = "Home - Usuario normal", showBackground = true, widthDp = 428, heightDp = 926)
@Composable
private fun HomeScreenRegularUserPreview() {
    RepertoireTheme {
        HomeScreen(isDirector = false)
    }
}

@Preview(name = "Home - Director", showBackground = true, widthDp = 428, heightDp = 1060)
@Composable
private fun HomeScreenDirectorPreview() {
    RepertoireTheme {
        HomeScreen(isDirector = true)
    }
}
