package dev.aleosh.repertoire.features.home.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import dev.aleosh.repertoire.features.home.presentation.components.HomeWeeklySchemeButton

@Composable
fun HomeScreen(
    userName: String = "Alexis",
    avatarUri: String? = null,
    groupName: String = "Ascensión del Señor",
    isDirector: Boolean = true,
    onProfileClick: () -> Unit = {},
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
    val dimens = RepertoireTheme.dimens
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimens.screenHorizontal, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = dimens.contentMaxWidth)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                HomeHeader(
                    userName = userName,
                    groupSubtitle = groupName,
                    avatarUrl = avatarUri,
                    onProfileClick = onProfileClick,
                    onMyGroupClick = onMyGroupClick,
                    onSwitchAccountClick = onSwitchAccountClick,
                    onWaitingInvitationClick = onWaitingInvitationClick
                )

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
                            "Mi perfil" -> onProfileClick()
                            "Mi grupo" -> onMyGroupClick()
                            "Cambiar de cuenta" -> onSwitchAccountClick()
                            "Crear perfil" -> onStartPageClick()
                            "Página de espera" -> onWaitingInvitationClick()
                            "Adviento", "Navidad", "Difunto" ->
                                onWeeklySchemaClick("Esquema de $option")
                        }
                    },
                    onVoiceSearchClick = {}
                )

                HomeWeeklySchemeButton(
                    onClick = { onWeeklySchemaClick("Esquema Semanal") }
                )

                HomeRehearsalSection(
                    onStartRehearsalClick = onRehearsalSchemasClick
                )

                if (isDirector) {
                    HomeDirectorSection(
                        onAddSongClick = onAddSongClick,
                        onFirstOptionClick = onPublishSchemaClick,
                        onSecondOptionClick = onPublishedSchemasClick
                    )
                }
            }
        }
    }
}

private val HomeSearchOptions = listOf(
    "Esquema semanal",
    "Esquemas de ensayo",
    "Añadir canto",
    "Publicar esquema",
    "Esquemas",
    "Mi perfil",
    "Mi grupo",
    "Cambiar de cuenta",
    "Crear perfil",
    "Página de espera",
    "Adviento",
    "Navidad",
    "Difunto"
)

@Preview(name = "HOME 01 - Director", showBackground = true, widthDp = 430, heightDp = 932)
@Composable
private fun HomeScreenDirectorPreview() {
    RepertoireTheme {
        HomeScreen(isDirector = true)
    }
}

@Preview(name = "HOME 01 - Usuario normal", showBackground = true, widthDp = 430, heightDp = 932)
@Composable
private fun HomeScreenRegularUserPreview() {
    RepertoireTheme {
        HomeScreen(isDirector = false)
    }
}
