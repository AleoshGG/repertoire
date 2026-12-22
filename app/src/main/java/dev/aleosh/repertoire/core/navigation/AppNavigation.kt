package dev.aleosh.repertoire.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import dev.aleosh.repertoire.features.auth.presentation.model.AuthHelpers
import dev.aleosh.repertoire.features.auth.presentation.model.AuthMockData
import dev.aleosh.repertoire.features.auth.presentation.model.UserAccount
import dev.aleosh.repertoire.features.auth.presentation.screens.StartPageScreen
import dev.aleosh.repertoire.features.auth.presentation.screens.SwitchAccountScreen
import dev.aleosh.repertoire.features.home.presentation.screens.HomeScreen
import dev.aleosh.repertoire.features.home.presentation.screens.WaitingInvitationScreen
import dev.aleosh.repertoire.features.profiles.presentation.model.ProfileMockData
import dev.aleosh.repertoire.features.profiles.presentation.screens.MyGroupScreen
import dev.aleosh.repertoire.features.profiles.presentation.screens.MyProfileScreen
import dev.aleosh.repertoire.features.schemas.presentation.model.PublishedSchemaItem
import dev.aleosh.repertoire.features.schemas.presentation.model.SchemaFilter
import dev.aleosh.repertoire.features.schemas.presentation.model.SchemaMockData
import dev.aleosh.repertoire.features.schemas.presentation.model.SchemaSongSlot
import dev.aleosh.repertoire.features.schemas.presentation.screens.ChooseSongScreen
import dev.aleosh.repertoire.features.schemas.presentation.screens.PublishSchemaScreen
import dev.aleosh.repertoire.features.schemas.presentation.screens.PublishedSchemasScreen
import dev.aleosh.repertoire.features.schemas.presentation.screens.RehearsalSchemasScreen
import dev.aleosh.repertoire.features.schemas.presentation.screens.WeeklySchemaScreen
import dev.aleosh.repertoire.features.songs.presentation.model.AutoSaveStatus
import dev.aleosh.repertoire.features.songs.presentation.model.PresentationSong
import dev.aleosh.repertoire.features.songs.presentation.model.RepertoireFilter
import dev.aleosh.repertoire.features.songs.presentation.model.SongDraftState
import dev.aleosh.repertoire.features.songs.presentation.model.SongMockData
import dev.aleosh.repertoire.features.songs.presentation.screens.AddSongScreen
import dev.aleosh.repertoire.features.songs.presentation.screens.PresentationModeScreen
import dev.aleosh.repertoire.features.songs.presentation.screens.RehearsalModeScreen
import dev.aleosh.repertoire.features.songs.presentation.screens.RepertoireScreen
import dev.aleosh.repertoire.features.songs.presentation.screens.SongDetailScreen
import dev.aleosh.repertoire.features.songs.presentation.screens.SongInfoScreen
import dev.aleosh.repertoire.features.songs.presentation.screens.SongLyricsScreen
import kotlinx.coroutines.delay

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    var savedAccounts by remember { mutableStateOf(AuthMockData.savedAccounts) }
    var activeAccountId by remember { mutableStateOf(AuthMockData.savedAccounts.first().id) }
    val activeAccount = savedAccounts.firstOrNull { it.id == activeAccountId }
        ?: savedAccounts.first()
    var groupProfile by remember { mutableStateOf(ProfileMockData.defaultGroup) }
    var repertoireSongs by remember { mutableStateOf(SongMockData.repertoireSongs) }
    var publishedSchemas by remember { mutableStateOf(SchemaMockData.publishedSchemas) }
    var publishTemplateName by remember { mutableStateOf(SchemaMockData.templates.first().name) }
    var publishSchemaName by remember { mutableStateOf("") }
    var publishSlots by remember { mutableStateOf(SchemaMockData.templates.first().slots) }
    var editingSchemaId by remember { mutableStateOf<String?>(null) }
    var activeViewingSchemaSlots by remember { mutableStateOf<List<SchemaSongSlot>?>(null) }
    var activeRehearsalSongs by remember { mutableStateOf<List<PresentationSong>?>(null) }
    var songDraft by remember { mutableStateOf(SongDraftState()) }
    var editingSongId by remember { mutableStateOf<String?>(null) }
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
        if (!navController.popBackStack(AppScreens.Home.route, inclusive = false)) {
            navController.navigate(AppScreens.Home.route) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val savePublishedSchemaAndGoHome: () -> Unit = {
        val isWeekly = publishTemplateName.equals(
            SchemaMockData.WEEKLY_TEMPLATE_NAME,
            ignoreCase = true
        )
        val resolvedName = if (isWeekly) {
            SchemaMockData.WEEKLY_TEMPLATE_NAME
        } else {
            publishSchemaName.trim().ifBlank { publishTemplateName }
        }
        val targetId = editingSchemaId ?: if (isWeekly) {
            "pub_semanal"
        } else {
            "pub_${System.currentTimeMillis()}"
        }
        val newItem = PublishedSchemaItem(
            id = targetId,
            name = resolvedName,
            templateName = publishTemplateName,
            slots = publishSlots,
            isRecent = true,
            recentLabel = "Ahora",
            needsRehearsal = true,
            rehearsalLabel = "Por ensayar"
        )
        publishedSchemas = listOf(newItem) + publishedSchemas.filterNot { it.id == targetId }
        editingSchemaId = null
        publishSchemaName = ""
        navigateHome()
    }

    val navigateRepertoireWithFilter: (RepertoireFilter) -> Unit = { filter ->
        val filterArg = if (filter == RepertoireFilter.Recent) {
            AppScreens.Repertoire.FILTER_RECENT
        } else {
            AppScreens.Repertoire.FILTER_ALL
        }
        navController.navigate(AppScreens.Repertoire.createRoute(filterArg)) {
            popUpTo(AppScreens.Home.route) { inclusive = false }
            launchSingleTop = true
        }
    }

    val navigateRepertoire: () -> Unit = {
        navigateRepertoireWithFilter(RepertoireFilter.All)
    }

    val navigateToEditorStep: (Int) -> Unit = { step ->
        when (step) {
            1 -> {
                if (!navController.popBackStack(AppScreens.SongLyrics.route, inclusive = false)) {
                    navController.navigate(AppScreens.SongLyrics.route) { launchSingleTop = true }
                }
            }
            2 -> {
                navController.navigate(AppScreens.SongInfo.route) { launchSingleTop = true }
            }
        }
    }

    val initialDestination = remember {
        if (AuthMockData.savedAccounts.isNotEmpty()) {
            AppScreens.SwitchAccount.route
        } else {
            AppScreens.StartPage.route
        }
    }

    NavHost(
        navController = navController,
        startDestination = initialDestination,
    ) {
        composable(AppScreens.StartPage.route) {
            StartPageScreen(
                onContinueClick = { nickname, hash, avatarUri ->
                    val newAccount = UserAccount(
                        id = "acc_${System.currentTimeMillis()}",
                        nickname = nickname,
                        hash = hash,
                        initials = AuthHelpers.initialsFromNickname(nickname),
                        avatarColor = AuthMockData.avatarPalette[savedAccounts.size % AuthMockData.avatarPalette.size],
                        avatarUri = avatarUri
                    )
                    savedAccounts = listOf(newAccount) + savedAccounts.filterNot {
                        it.nickname.equals(nickname, ignoreCase = true)
                    }
                    activeAccountId = newAccount.id
                    navController.navigate(AppScreens.WaitingInvitation.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(AppScreens.SwitchAccount.route) {
            SwitchAccountScreen(
                accounts = savedAccounts,
                activeAccountId = activeAccount.id,
                onAccountSwitched = { selected ->
                    activeAccountId = selected.id
                    navigateHome()
                },
                onAddAccountClick = {
                    navController.navigate(AppScreens.StartPage.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(AppScreens.WaitingInvitation.route) {
            WaitingInvitationScreen(
                nickname = activeAccount.nickname,
                hash = activeAccount.hash,
                initials = activeAccount.initials,
                avatarUri = activeAccount.avatarUri,
                onStartGroupClick = {
                    navController.navigate(AppScreens.MyGroup.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(AppScreens.MyGroup.route) {
            MyGroupScreen(
                group = groupProfile,
                onBackClick = {
                    if (!navController.popBackStack()) {
                        navigateHome()
                    }
                },
                onGroupPhotoSelected = { uri ->
                    groupProfile = groupProfile.copy(avatarUri = uri)
                },
                onToggleAdmin = { target ->
                    groupProfile = groupProfile.copy(
                        members = groupProfile.members.map { member ->
                            if (member.id == target.id) {
                                member.copy(isAdmin = !member.isAdmin)
                            } else {
                                member
                            }
                        }
                    )
                },
                onRemoveMember = { target ->
                    groupProfile = groupProfile.copy(
                        members = groupProfile.members.filterNot { it.id == target.id }
                    )
                }
            )
        }

        composable(AppScreens.MyProfile.route) {
            MyProfileScreen(
                initialNickname = activeAccount.nickname,
                userHash = activeAccount.hash,
                initialAvatarUri = activeAccount.avatarUri,
                onBackClick = { navController.popBackStack() },
                onSaveChangesClick = { updatedName, updatedAvatarUri ->
                    savedAccounts = savedAccounts.map { account ->
                        if (account.id == activeAccount.id) {
                            account.copy(
                                nickname = updatedName,
                                initials = AuthHelpers.initialsFromNickname(updatedName),
                                avatarUri = updatedAvatarUri
                            )
                        } else {
                            account
                        }
                    }
                    navController.popBackStack()
                },
                onSwitchAccountClick = {
                    navController.navigate(AppScreens.SwitchAccount.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(AppScreens.Home.route) {
            HomeScreen(
                userName = activeAccount.nickname,
                avatarUri = activeAccount.avatarUri,
                groupName = groupProfile.name,
                onProfileClick = {
                    navController.navigate(AppScreens.MyProfile.route)
                },
                onSwitchAccountClick = {
                    navController.navigate(AppScreens.SwitchAccount.route)
                },
                onMyGroupClick = {
                    navController.navigate(AppScreens.MyGroup.route)
                },
                onStartPageClick = {
                    navController.navigate(AppScreens.StartPage.route)
                },
                onWaitingInvitationClick = {
                    navController.navigate(AppScreens.WaitingInvitation.route)
                },
                onWeeklySchemaClick = { title ->
                    activeViewingSchemaSlots = null
                    navController.navigate(AppScreens.WeeklySchema.createRoute(title))
                },
                onPublishSchemaClick = {
                    editingSchemaId = null
                    publishTemplateName = SchemaMockData.templates.first().name
                    publishSchemaName = ""
                    publishSlots = SchemaMockData.templates.first().slots
                    navController.navigate(AppScreens.PublishSchema.route)
                },
                onPublishedSchemasClick = {
                    navController.navigate(
                        AppScreens.PublishedSchemas.createRoute(AppScreens.PublishedSchemas.FILTER_ALL)
                    )
                },
                onRehearsalSchemasClick = {
                    navController.navigate(AppScreens.RehearsalSchemas.route)
                },
                onAddSongClick = {
                    editingSongId = null
                    songDraft = SongDraftState()
                    navController.navigate(AppScreens.AddSong.route)
                },
                onRepertoireClick = navigateRepertoire
            )
        }

        composable(
            route = AppScreens.PublishedSchemas.route,
            arguments = listOf(
                navArgument(AppScreens.PublishedSchemas.FILTER_ARG) {
                    type = NavType.StringType
                    defaultValue = AppScreens.PublishedSchemas.FILTER_ALL
                }
            )
        ) { backStackEntry ->
            val filterArg = backStackEntry.arguments
                ?.getString(AppScreens.PublishedSchemas.FILTER_ARG)
                ?: AppScreens.PublishedSchemas.FILTER_ALL
            val initialFilter = when (filterArg) {
                AppScreens.PublishedSchemas.FILTER_RECENT -> SchemaFilter.Recent
                AppScreens.PublishedSchemas.FILTER_TO_REHEARSE -> SchemaFilter.ToRehearse
                else -> SchemaFilter.All
            }

            PublishedSchemasScreen(
                schemas = publishedSchemas,
                initialFilter = initialFilter,
                onBackClick = { navController.popBackStack() },
                onCreateSchemaClick = {
                    editingSchemaId = null
                    publishTemplateName = SchemaMockData.templates.first().name
                    publishSchemaName = ""
                    publishSlots = SchemaMockData.templates.first().slots
                    navController.navigate(AppScreens.PublishSchema.route)
                },
                onOpenSchemaClick = { schema ->
                    activeViewingSchemaSlots = schema.slots
                    navController.navigate(AppScreens.WeeklySchema.createRoute(schema.name))
                },
                onEditSchemaClick = { schema ->
                    editingSchemaId = schema.id
                    publishTemplateName = schema.templateName
                    publishSchemaName = if (schema.templateName.equals(
                            SchemaMockData.WEEKLY_TEMPLATE_NAME,
                            ignoreCase = true
                        )
                    ) {
                        ""
                    } else {
                        schema.name
                    }
                    publishSlots = schema.slots
                    navController.navigate(AppScreens.PublishSchema.route)
                },
                onDeleteSchemaConfirm = { schemaId ->
                    publishedSchemas = publishedSchemas.filterNot { it.id == schemaId }
                }
            )
        }

        composable(
            route = AppScreens.Repertoire.route,
            arguments = listOf(
                navArgument(AppScreens.Repertoire.FILTER_ARG) {
                    type = NavType.StringType
                    defaultValue = AppScreens.Repertoire.FILTER_ALL
                }
            )
        ) { backStackEntry ->
            val filterArg = backStackEntry.arguments
                ?.getString(AppScreens.Repertoire.FILTER_ARG)
                ?: AppScreens.Repertoire.FILTER_ALL
            val initialFilter = if (filterArg == AppScreens.Repertoire.FILTER_RECENT) {
                RepertoireFilter.Recent
            } else {
                RepertoireFilter.All
            }

            RepertoireScreen(
                songs = repertoireSongs,
                initialFilter = initialFilter,
                onSongClick = { songId ->
                    navController.navigate(AppScreens.SongDetail.createRoute(songId))
                },
                onNavigateHome = navigateHome,
                onAddSongClick = {
                    editingSongId = null
                    songDraft = SongDraftState(title = "", sections = emptyList())
                    navController.navigate(AppScreens.AddSong.route)
                },
                onEditSongClick = { song ->
                    editingSongId = song.id
                    songDraft = song.toSongDraft()
                    navController.navigate(AppScreens.SongLyrics.route)
                },
                onDeleteSongConfirm = { songId ->
                    repertoireSongs = repertoireSongs.filterNot { it.id == songId }
                }
            )
        }

        composable(
            route = AppScreens.SongDetail.route,
            arguments = listOf(
                navArgument(AppScreens.SongDetail.SONG_ID_ARG) {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val songId = backStackEntry.arguments
                ?.getString(AppScreens.SongDetail.SONG_ID_ARG)
                .orEmpty()
            val song = repertoireSongs.firstOrNull { it.id == songId }
                ?: repertoireSongs.firstOrNull()

            if (song != null) {
                SongDetailScreen(
                    song = song,
                    onBackClick = { navController.popBackStack() },
                    onEditClick = {
                        editingSongId = song.id
                        songDraft = song.toSongDraft()
                        navController.navigate(AppScreens.SongLyrics.route)
                    },
                    onDeleteConfirm = {
                        repertoireSongs = repertoireSongs.filterNot { it.id == song.id }
                        navController.popBackStack()
                    }
                )
            }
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
                songs = activeViewingSchemaSlots ?: SchemaMockData.weeklySchemaSongs,
                onBackClick = { navController.popBackStack() },
                onPresentationModeClick = { songIndex ->
                    navController.navigate(AppScreens.PresentationMode.createRoute(songIndex))
                }
            )
        }

        composable(AppScreens.PublishSchema.route) {
            PublishSchemaScreen(
                selectedTemplateName = publishTemplateName,
                schemaName = publishSchemaName,
                slots = publishSlots,
                onTemplateSelected = { name ->
                    publishTemplateName = name
                    if (name.equals(SchemaMockData.WEEKLY_TEMPLATE_NAME, ignoreCase = true)) {
                        publishSchemaName = ""
                    }
                    val template = SchemaMockData.templates.firstOrNull { it.name == name }
                    if (template != null) {
                        publishSlots = template.slots
                    }
                },
                onSchemaNameChange = { publishSchemaName = it },
                onAddSlotClick = {
                    val nextIndex = publishSlots.size + 1
                    publishSlots = publishSlots + SchemaSongSlot(
                        id = "extra_$nextIndex",
                        momentTitle = "Canto adicional $nextIndex",
                        songTitle = "Seleccionar canto",
                        presentationIndex = 0
                    )
                },
                onBackClick = { navController.popBackStack() },
                onSlotClick = { slotIndex ->
                    navController.navigate(AppScreens.ChooseSong.createRoute(slotIndex))
                },
                onPublishComplete = savePublishedSchemaAndGoHome
            )
        }

        composable(
            route = AppScreens.ChooseSong.route,
            arguments = listOf(
                navArgument(AppScreens.ChooseSong.SLOT_INDEX_ARG) {
                    type = NavType.IntType
                    defaultValue = 0
                }
            )
        ) { backStackEntry ->
            val slotIndex = backStackEntry.arguments
                ?.getInt(AppScreens.ChooseSong.SLOT_INDEX_ARG)
                ?: 0

            ChooseSongScreen(
                slots = publishSlots,
                initialSlotIndex = slotIndex,
                onBackClick = { navController.popBackStack() },
                onSongSelectedForSlot = { slotId, songTitle ->
                    publishSlots = publishSlots.map { slot ->
                        if (slot.id == slotId) slot.copy(songTitle = songTitle) else slot
                    }
                },
                onPreviewSongClick = { songIndex ->
                    navController.navigate(AppScreens.PresentationMode.createRoute(songIndex))
                },
                onPublishComplete = savePublishedSchemaAndGoHome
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

        composable(AppScreens.RehearsalSchemas.route) {
            RehearsalSchemasScreen(
                schemas = publishedSchemas,
                songs = repertoireSongs,
                onBackClick = { navController.popBackStack() },
                onSchemaClick = { schema ->
                    val mappedSongs = schema.slots.map { slot ->
                        val base = SongMockData.presentationSongs.getOrElse(slot.presentationIndex) {
                            SongMockData.presentationSongs.first()
                        }
                        base.copy(
                            id = "${schema.id}_${slot.id}",
                            title = slot.songTitle,
                            categoryLabel = slot.momentTitle
                        )
                    }
                    activeRehearsalSongs = mappedSongs.ifEmpty { SongMockData.presentationSongs }
                    navController.navigate(
                        AppScreens.RehearsalMode.createRoute(songIndex = 0, isSchemaMode = true)
                    )
                },
                onSongClick = { songItem ->
                    val singleSong = PresentationSong(
                        id = songItem.id,
                        title = songItem.title,
                        categoryLabel = songItem.categoryLabel,
                        sections = songItem.resolveSections()
                    )
                    activeRehearsalSongs = listOf(singleSong)
                    navController.navigate(
                        AppScreens.RehearsalMode.createRoute(songIndex = 0, isSchemaMode = false)
                    )
                }
            )
        }

        composable(
            route = AppScreens.RehearsalMode.route,
            arguments = listOf(
                navArgument(AppScreens.RehearsalMode.SONG_INDEX_ARG) {
                    type = NavType.IntType
                    defaultValue = 0
                },
                navArgument(AppScreens.RehearsalMode.SCHEMA_MODE_ARG) {
                    type = NavType.BoolType
                    defaultValue = true
                }
            )
        ) { backStackEntry ->
            val songIndex = backStackEntry.arguments
                ?.getInt(AppScreens.RehearsalMode.SONG_INDEX_ARG)
                ?: 0
            val isSchemaMode = backStackEntry.arguments
                ?.getBoolean(AppScreens.RehearsalMode.SCHEMA_MODE_ARG)
                ?: true

            RehearsalModeScreen(
                initialSongIndex = songIndex,
                isSchemaMode = isSchemaMode,
                songs = activeRehearsalSongs ?: SongMockData.presentationSongs,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(AppScreens.AddSong.route) {
            AddSongScreen(
                onBackClick = { navController.popBackStack() },
                onStartBlankTextSong = {
                    editingSongId = null
                    songDraft = SongDraftState(title = "", sections = emptyList())
                    navController.navigate(AppScreens.SongLyrics.route)
                },
                onImportSongMethod = { _, sourceInput ->
                    editingSongId = null
                    songDraft = SongDraftState(
                        title = sourceInput.ifBlank { "Jerusalén Ciudad Santa" },
                        sections = SongMockData.defaultDraftSections
                    )
                    navController.navigate(AppScreens.SongLyrics.route)
                }
            )
        }

        composable(AppScreens.SongLyrics.route) {
            SongLyricsScreen(
                draft = songDraft,
                autoSaveStatus = autoSaveStatus,
                onDraftChange = updateDraft,
                onManualSaveClick = triggerManualSave,
                onBackClick = { navController.popBackStack() },
                onNextStepClick = { navigateToEditorStep(2) },
                onStepSelected = navigateToEditorStep
            )
        }

        composable(AppScreens.SongInfo.route) {
            SongInfoScreen(
                draft = songDraft,
                autoSaveStatus = autoSaveStatus,
                onDraftChange = updateDraft,
                onManualSaveClick = triggerManualSave,
                onBackClick = { navController.popBackStack() },
                onSaveSongClick = {
                    if (songDraft.hasValidChordsSyntax()) {
                        val savedId = editingSongId ?: "song_${System.currentTimeMillis()}"
                        val savedItem = songDraft.toRepertoireSongItem(id = savedId)
                        repertoireSongs = listOf(savedItem) + repertoireSongs.filterNot { it.id == savedId }
                        editingSongId = null
                        triggerManualSave()
                        navigateRepertoireWithFilter(RepertoireFilter.Recent)
                    } else {
                        autoSaveStatus = AutoSaveStatus.InvalidSyntax
                    }
                },
                onStepSelected = navigateToEditorStep
            )
        }
    }
}
