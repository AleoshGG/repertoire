package dev.aleosh.repertoire.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dev.aleosh.repertoire.features.home.presentation.screens.HomeScreen
import dev.aleosh.repertoire.features.schemas.presentation.screens.ChooseSongScreen
import dev.aleosh.repertoire.features.schemas.presentation.screens.PublishSchemaScreen
import dev.aleosh.repertoire.features.schemas.presentation.screens.WeeklySchemaScreen
import dev.aleosh.repertoire.features.songs.presentation.model.AutoSaveStatus
import dev.aleosh.repertoire.features.songs.presentation.model.SongDraftState
import dev.aleosh.repertoire.features.songs.presentation.screens.AddSongScreen
import dev.aleosh.repertoire.features.songs.presentation.screens.PresentationModeScreen
import dev.aleosh.repertoire.features.songs.presentation.screens.RepertoireScreen
import dev.aleosh.repertoire.features.songs.presentation.screens.SongChordsScreen
import dev.aleosh.repertoire.features.songs.presentation.screens.SongLyricsScreen
import kotlinx.coroutines.delay

private const val SELECTED_SLOT_ID_KEY = "selected_slot_id"
private const val SELECTED_SONG_TITLE_KEY = "selected_song_title"

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    var songDraft by remember { mutableStateOf(SongDraftState()) }
    var draftChangeVersion by remember { mutableIntStateOf(0) }
    var autoSaveStatus by remember { mutableStateOf(AutoSaveStatus.Idle) }

    LaunchedEffect(draftChangeVersion) {
        if (draftChangeVersion > 0) {
            if (!songDraft.hasValidChordsSyntax()) {
                autoSaveStatus = AutoSaveStatus.InvalidSyntax
            } else {
                autoSaveStatus = AutoSaveStatus.Saving
                delay(750)
                if (songDraft.hasValidChordsSyntax()) {
                    autoSaveStatus = AutoSaveStatus.Saved
                    delay(2000)
                    autoSaveStatus = AutoSaveStatus.Idle
                } else {
                    autoSaveStatus = AutoSaveStatus.InvalidSyntax
                }
            }
        }
    }

    val updateDraft: (SongDraftState) -> Unit = { updated ->
        songDraft = updated
        draftChangeVersion++
    }

    val triggerManualSave: () -> Unit = {
        draftChangeVersion++
    }

    val navigateHome: () -> Unit = {
        navController.popBackStack(AppScreens.Home.route, inclusive = false)
    }

    val navigateRepertoire: () -> Unit = {
        navController.navigate(AppScreens.Repertoire.route) {
            popUpTo(AppScreens.Home.route) { inclusive = false }
            launchSingleTop = true
        }
    }

    val navigateToWizardStep: (Int) -> Unit = { step ->
        when (step) {
            1 -> {
                if (!navController.popBackStack(AppScreens.AddSong.route, inclusive = false)) {
                    navController.navigate(AppScreens.AddSong.route) { launchSingleTop = true }
                }
            }
            2 -> {
                if (!navController.popBackStack(AppScreens.SongLyrics.route, inclusive = false)) {
                    navController.navigate(AppScreens.SongLyrics.route) { launchSingleTop = true }
                }
            }
            3 -> {
                navController.navigate(AppScreens.SongChords.route) { launchSingleTop = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = AppScreens.Home.route,
    ) {
        composable(AppScreens.Home.route) {
            HomeScreen(
                onWeeklySchemaClick = { title ->
                    navController.navigate(AppScreens.WeeklySchema.createRoute(title))
                },
                onPublishSchemaClick = {
                    navController.navigate(AppScreens.PublishSchema.route)
                },
                onAddSongClick = {
                    navController.navigate(AppScreens.AddSong.route)
                },
                onRepertoireClick = navigateRepertoire
            )
        }

        composable(AppScreens.Repertoire.route) {
            RepertoireScreen(
                onSongClick = { songIndex ->
                    navController.navigate(AppScreens.PresentationMode.createRoute(songIndex))
                },
                onNavigateHome = navigateHome
            )
        }

        composable(
            route = AppScreens.WeeklySchema.route,
            arguments = listOf(
                navArgument(AppScreens.WeeklySchema.TITLE_ARG) {
                    type = NavType.StringType
                    defaultValue = "Esquema Semanal"
                }
            )
        ) { backStackEntry ->
            val title = backStackEntry.arguments
                ?.getString(AppScreens.WeeklySchema.TITLE_ARG)
                .orEmpty()
                .ifBlank { "Esquema Semanal" }

            WeeklySchemaScreen(
                screenTitle = title,
                onBackClick = { navController.popBackStack() },
                onPresentationModeClick = { songIndex ->
                    navController.navigate(AppScreens.PresentationMode.createRoute(songIndex))
                },
                onNavigateHome = navigateHome,
                onNavigateRepertoire = navigateRepertoire
            )
        }

        composable(AppScreens.PublishSchema.route) { backStackEntry ->
            val selectedSlotId by backStackEntry.savedStateHandle
                .getStateFlow<String?>(SELECTED_SLOT_ID_KEY, null)
                .collectAsState()
            val selectedSongTitle by backStackEntry.savedStateHandle
                .getStateFlow<String?>(SELECTED_SONG_TITLE_KEY, null)
                .collectAsState()

            val selectedSongResult = if (selectedSlotId != null && selectedSongTitle != null) {
                selectedSlotId!! to selectedSongTitle!!
            } else {
                null
            }

            PublishSchemaScreen(
                onBackClick = { navController.popBackStack() },
                onSlotClick = { slotId, slotTitle ->
                    navController.navigate(AppScreens.ChooseSong.createRoute(slotId, slotTitle))
                },
                onNavigateHome = navigateHome,
                onNavigateRepertoire = navigateRepertoire,
                selectedSongResult = selectedSongResult,
                onSongResultConsumed = {
                    backStackEntry.savedStateHandle.remove<String>(SELECTED_SLOT_ID_KEY)
                    backStackEntry.savedStateHandle.remove<String>(SELECTED_SONG_TITLE_KEY)
                }
            )
        }

        composable(
            route = AppScreens.ChooseSong.route,
            arguments = listOf(
                navArgument(AppScreens.ChooseSong.SLOT_ID_ARG) { type = NavType.StringType },
                navArgument(AppScreens.ChooseSong.SLOT_TITLE_ARG) { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val slotId = backStackEntry.arguments
                ?.getString(AppScreens.ChooseSong.SLOT_ID_ARG)
                .orEmpty()
            val slotTitle = backStackEntry.arguments
                ?.getString(AppScreens.ChooseSong.SLOT_TITLE_ARG)
                .orEmpty()
                .ifBlank { "Entrada" }

            ChooseSongScreen(
                slotTitle = slotTitle,
                onBackClick = { navController.popBackStack() },
                onSongSelected = { songTitle ->
                    navController.previousBackStackEntry?.savedStateHandle?.apply {
                        set(SELECTED_SLOT_ID_KEY, slotId)
                        set(SELECTED_SONG_TITLE_KEY, songTitle)
                    }
                    navController.popBackStack()
                },
                onNavigateHome = navigateHome,
                onNavigateRepertoire = navigateRepertoire
            )
        }

        composable(
            route = AppScreens.PresentationMode.route,
            arguments = listOf(
                navArgument(AppScreens.PresentationMode.SONG_INDEX_ARG) {
                    type = NavType.IntType
                    defaultValue = 0
                }
            )
        ) { backStackEntry ->
            val songIndex = backStackEntry.arguments
                ?.getInt(AppScreens.PresentationMode.SONG_INDEX_ARG)
                ?: 0

            PresentationModeScreen(
                initialSongIndex = songIndex,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(AppScreens.AddSong.route) {
            AddSongScreen(
                draft = songDraft,
                autoSaveStatus = autoSaveStatus,
                onDraftChange = updateDraft,
                onManualSaveClick = triggerManualSave,
                onBackClick = { navController.popBackStack() },
                onWriteSongClick = { navigateToWizardStep(2) },
                onStepSelected = navigateToWizardStep
            )
        }

        composable(AppScreens.SongLyrics.route) {
            SongLyricsScreen(
                draft = songDraft,
                autoSaveStatus = autoSaveStatus,
                onDraftChange = updateDraft,
                onManualSaveClick = triggerManualSave,
                onBackClick = { navController.popBackStack() },
                onGoToChordsClick = { navigateToWizardStep(3) },
                onStepSelected = navigateToWizardStep
            )
        }

        composable(AppScreens.SongChords.route) {
            SongChordsScreen(
                draft = songDraft,
                autoSaveStatus = autoSaveStatus,
                onDraftChange = updateDraft,
                onManualSaveClick = triggerManualSave,
                onBackClick = { navController.popBackStack() },
                onFinishSongClick = {
                    if (songDraft.hasValidChordsSyntax()) {
                        triggerManualSave()
                        navigateHome()
                    } else {
                        autoSaveStatus = AutoSaveStatus.InvalidSyntax
                    }
                },
                onStepSelected = navigateToWizardStep
            )
        }
    }
}
