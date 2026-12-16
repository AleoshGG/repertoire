package dev.aleosh.repertoire.features.songs.presentation.model

import androidx.compose.runtime.Immutable

@Immutable
data class SongSection(
    val id: String,
    val isChorus: Boolean,
    val lyrics: String,
    val chordedLyrics: String = lyrics
)

@Immutable
data class PresentationSong(
    val id: String,
    val title: String,
    val categoryLabel: String,
    val sections: List<SongSection>
)

@Immutable
data class SongDraftState(
    val title: String = "Jerusalén Ciudad Santa",
    val isLiturgical: Boolean = true,
    val liturgicalSeason: String = "Ordinario",
    val songType: String = "Entrada",
    val usedInAdoration: Boolean = true,
    val usedInMeditation: Boolean = true,
    val usedInRosary: Boolean = true,
    val rosaryType: String = "Difuntos",
    val usedInAnimation: Boolean = true,
    val usedInProcessions: Boolean = true,
    val differentUses: Boolean = true,
    val sections: List<SongSection> = SongMockData.defaultDraftSections
)

object SongMockData {
    val liturgicalSeasons: List<String> = listOf(
        "Ordinario",
        "Adviento",
        "Navidad",
        "Cuaresma",
        "Pascua",
        "Solemnidades"
    )

    val songTypes: List<String> = listOf(
        "Entrada",
        "Acto Penitencial",
        "Gloria",
        "Salmo",
        "Aleluya",
        "Ofertorio",
        "Santo",
        "Padre Nuestro",
        "Cordero",
        "Comunión",
        "Salida"
    )

    val rosaryTypes: List<String> = listOf(
        "Difuntos",
        "Misterios Gozosos",
        "Misterios Dolorosos",
        "Misterios Gloriosos",
        "Misterios Luminosos"
    )

    val defaultDraftSections: List<SongSection> = listOf(
        SongSection(
            id = "coro_1",
            isChorus = true,
            lyrics = """
                Jerusalén ciudad Santa
                Jerusalén celestial
                Tus umbrales están
                Pisando nuestros pies
                Para alabar al Dios de Israel
                Para adorar al Señor.
            """.trimIndent(),
            chordedLyrics = """
                J[G]erusal[D]én c[C]iudad santa[G]
                [G]Jerusal[D]én c[C]elestial[G]
                [G]tus um[D]brales [C]están[G]
                [G]pisando [D]nues[C]tros pies[G]
                [G]para alabar,[D] al [C]Dios de Israel[G]
                [G]para ado[D]rar [C]al Señor.[G]
            """.trimIndent()
        ),
        SongSection(
            id = "estrofa_1",
            isChorus = false,
            lyrics = """
                Por él somos pueblo reunido
                nación consagrada
                sacerdocio real
                por él vivimos la unidad.
            """.trimIndent(),
            chordedLyrics = """
                [G]Por él so[D]mos pue[C]blo reunido[G]
                [G]nación [D]consa[C]grada[G]
                [G]sacerdo[D]cio re[C]al[G]
                [G]por él vi[D]vimos [C]la unidad.[G]
            """.trimIndent()
        )
    )

    val initialLyricsEditorDraft: String = """
        Mira tu pueblo reunido
        Mira tu pueblo Señor
        Danos cuerpo y sangre
        de tu Hijo Jesucristo
        para vivir en comunión.
    """.trimIndent()

    val presentationSongs: List<PresentationSong> = listOf(
        PresentationSong(
            id = "jerusalen",
            title = "Jerusalén Ciudad Santa",
            categoryLabel = "Canto de Entrada",
            sections = listOf(
                defaultDraftSections[0],
                defaultDraftSections[1],
                defaultDraftSections[1].copy(id = "estrofa_2")
            )
        ),
        PresentationSong(
            id = "piedad_em",
            title = "Piedad Em",
            categoryLabel = "Acto Penitencial",
            sections = listOf(
                SongSection(
                    id = "piedad_coro",
                    isChorus = true,
                    lyrics = "Señor ten piedad de nosotros\nCristo ten piedad de nosotros",
                    chordedLyrics = "[Em]Señor ten pie[D]dad de noso[C]tros[B7]\n[Em]Cristo ten pie[D]dad de noso[Em]tros"
                )
            )
        ),
        PresentationSong(
            id = "gloria_cielo",
            title = "Gloria a Dios en el Cielo",
            categoryLabel = "Gloria",
            sections = listOf(
                SongSection(
                    id = "gloria_coro",
                    isChorus = true,
                    lyrics = "Gloria a Dios en el cielo\ny en la tierra paz a los hombres",
                    chordedLyrics = "[G]Gloria a Dios en el [D]cielo\n[C]y en la tierra [D]paz a los hom[G]bres"
                )
            )
        ),
        PresentationSong(
            id = "aleluya_e",
            title = "Aleluya E",
            categoryLabel = "Aleluya",
            sections = listOf(
                SongSection(
                    id = "aleluya_coro",
                    isChorus = true,
                    lyrics = "Aleluya, aleluya\nTu palabra Señor es verdad",
                    chordedLyrics = "[E]Alelu[B]ya, ale[C#m]luya[A]\n[E]Tu palabra Se[B]ñor es ver[E]dad"
                )
            )
        ),
        PresentationSong(
            id = "hemos_entregado",
            title = "Hemos entregado",
            categoryLabel = "Ofertorio",
            sections = listOf(
                SongSection(
                    id = "ofertorio_coro",
                    isChorus = true,
                    lyrics = "Hemos entregado nuestras vidas al Señor\nno hay mayor bendición que ser de Él",
                    chordedLyrics = "[D]Hemos entre[A]gado nuestras [Bm]vidas al Se[G]ñor\n[D]no hay mayor ben[A]dición que ser de [D]Él"
                )
            )
        ),
        PresentationSong(
            id = "santo_c",
            title = "Santo en C",
            categoryLabel = "Santo",
            sections = listOf(
                SongSection(
                    id = "santo_coro",
                    isChorus = true,
                    lyrics = "Santo, Santo, Santo es el Señor\nDios del universo",
                    chordedLyrics = "[C]Santo, [G]Santo, [Am]Santo es el Se[F]ñor\n[C]Dios del uni[G]verso[C]"
                )
            )
        ),
        PresentationSong(
            id = "padre_nuestro",
            title = "Padre nuestro órgano",
            categoryLabel = "Padre Nuestro",
            sections = listOf(
                SongSection(
                    id = "padre_coro",
                    isChorus = false,
                    lyrics = "Padre nuestro que estás en el cielo\nsantificado sea tu Nombre",
                    chordedLyrics = "[C]Padre nuestro que es[Am]tás en el cielo\n[F]santificado [G]sea tu Nom[C]bre"
                )
            )
        ),
        PresentationSong(
            id = "cordero_corrido",
            title = "Cordero Corrido",
            categoryLabel = "Cordero",
            sections = listOf(
                SongSection(
                    id = "cordero_coro",
                    isChorus = true,
                    lyrics = "Cordero de Dios que quitas el pecado del mundo\nten piedad de nosotros",
                    chordedLyrics = "[G]Cordero de [D]Dios que quitas el pe[Em]cado del mun[C]do\n[G]ten pie[D]dad de noso[G]tros"
                )
            )
        ),
        PresentationSong(
            id = "ya_no_es_pan",
            title = "Ya no es pan y vino",
            categoryLabel = "Comunión",
            sections = listOf(
                SongSection(
                    id = "comunion_coro",
                    isChorus = true,
                    lyrics = "Ya no es pan y vino\nahora que eres cuerpo y sangre vives en mí",
                    chordedLyrics = "[D]Ya no es pan y [A]vino\n[Bm]ahora que eres [G]cuerpo y sangre [A]vives en [D]mí"
                )
            )
        )
    )
}
