package dev.aleosh.repertoire.core.navigation

import android.net.Uri

sealed class AppScreens(val route: String) {
    data object Home : AppScreens("home_screen")

    data object WeeklySchema : AppScreens("weekly_schema_screen?title={title}") {
        const val TITLE_ARG = "title"
        fun createRoute(title: String = "Esquema Semanal"): String =
            "weekly_schema_screen?title=${Uri.encode(title)}"
    }

    data object PublishSchema : AppScreens("publish_schema_screen")

    data object ChooseSong : AppScreens("choose_song_screen/{slotId}/{slotTitle}") {
        const val SLOT_ID_ARG = "slotId"
        const val SLOT_TITLE_ARG = "slotTitle"
        fun createRoute(slotId: String, slotTitle: String): String =
            "choose_song_screen/${Uri.encode(slotId)}/${Uri.encode(slotTitle)}"
    }

    data object PresentationMode : AppScreens("presentation_mode_screen?songIndex={songIndex}") {
        const val SONG_INDEX_ARG = "songIndex"
        fun createRoute(songIndex: Int = 0): String =
            "presentation_mode_screen?songIndex=$songIndex"
    }

    data object AddSong : AppScreens("add_song_screen")
    data object SongLyrics : AppScreens("song_lyrics_screen")
    data object SongChords : AppScreens("song_chords_screen")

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
