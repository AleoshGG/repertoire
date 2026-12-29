package dev.aleosh.repertoire.core.navigation

import android.net.Uri

sealed class AppScreens(val route: String) {
    data object StartPage : AppScreens("start_page_screen")
    data object SwitchAccount : AppScreens("switch_account_screen")
    data object WaitingInvitation : AppScreens("waiting_invitation_screen")
    data object MyGroup : AppScreens("my_group_screen")
    data object MyProfile : AppScreens("my_profile_screen")
    data object Home : AppScreens("home_screen")

    data object WeeklySchema : AppScreens("weekly_schema_screen?title={title}") {
        const val TITLE_ARG = "title"
        fun createRoute(title: String = "Esquema Semanal"): String =
            "weekly_schema_screen?title=${Uri.encode(title)}"
    }

    data object PublishSchema : AppScreens("publish_schema_screen")

    data object PublishedSchemas : AppScreens("published_schemas_screen?filter={filter}") {
        const val FILTER_ARG = "filter"
        const val FILTER_ALL = "all"
        const val FILTER_RECENT = "recent"
        const val FILTER_TO_REHEARSE = "to_rehearse"
        fun createRoute(filter: String = FILTER_ALL): String =
            "published_schemas_screen?filter=$filter"
    }

    data object ChooseSong : AppScreens("choose_song_screen?slotIndex={slotIndex}") {
        const val SLOT_INDEX_ARG = "slotIndex"
        fun createRoute(slotIndex: Int = 0): String =
            "choose_song_screen?slotIndex=$slotIndex"
    }

    data object PresentationMode : AppScreens("presentation_mode_screen?songIndex={songIndex}") {
        const val SONG_INDEX_ARG = "songIndex"
        fun createRoute(songIndex: Int = 0): String =
            "presentation_mode_screen?songIndex=$songIndex"
    }

    data object RehearsalSchemas : AppScreens("rehearsal_schemas_screen")

    data object RehearsalMode : AppScreens(
        "rehearsal_mode_screen?songIndex={songIndex}&schemaMode={schemaMode}"
    ) {
        const val SONG_INDEX_ARG = "songIndex"
        const val SCHEMA_MODE_ARG = "schemaMode"
        fun createRoute(songIndex: Int = 0, isSchemaMode: Boolean = true): String =
            "rehearsal_mode_screen?songIndex=$songIndex&schemaMode=$isSchemaMode"
    }

    data object AddSong : AppScreens("add_song_screen")
    data object SongLyrics : AppScreens("song_lyrics_screen")
    data object SongInfo : AppScreens("song_info_screen")

    data object Repertoire : AppScreens("repertoire_screen?filter={filter}") {
        const val FILTER_ARG = "filter"
        const val FILTER_ALL = "all"
        const val FILTER_RECENT = "recent"
        fun createRoute(filter: String = FILTER_ALL): String =
            "repertoire_screen?filter=$filter"
    }

    data object SongDetail : AppScreens("song_detail_screen/{songId}") {
        const val SONG_ID_ARG = "songId"
        fun createRoute(songId: String): String =
            "song_detail_screen/${Uri.encode(songId)}"
    }
}
