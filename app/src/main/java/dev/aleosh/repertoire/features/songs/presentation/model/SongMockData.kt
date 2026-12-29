package dev.aleosh.repertoire.features.songs.presentation.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import dev.aleosh.repertoire.core.ui.components.ChordLineParser

enum class AutoSaveStatus {
    Idle,
    Saving,
    Saved,
    InvalidSyntax
}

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

enum class RepertoireFilter(val label: String) {
    All("Todos"),
    Recent("Recientes")
}

@Immutable
data class RepertoireSongItem(
    val id: String,
    val title: String,
    val categoryLabel: String,
    val musicalKey: String,
    val isRecent: Boolean,
    val recentLabel: String? = null,
    val isLiturgical: Boolean = true,
    val liturgicalSeason: String = "Ordinario",
    val usedInAdoration: Boolean = true,
    val usedInMeditation: Boolean = false,
    val usedInRosary: Boolean = false,
    val rosaryType: String = "Difuntos",
    val usedInAnimation: Boolean = false,
    val usedInProcessions: Boolean = true,
    val differentUses: Boolean = false,
    val presentationIndex: Int = 0,
    val customSections: List<SongSection>? = null
) {
    fun resolveSections(): List<SongSection> =
        customSections
            ?: SongMockData.presentationSongs
                .getOrNull(presentationIndex)
                ?.sections
            ?: SongMockData.defaultDraftSections

    fun activeCharacteristics(): List<String> = buildList {
        if (usedInAdoration) add("Adoración al Santísimo")
        if (usedInMeditation) add("Meditación")
        if (usedInRosary) add("Rosarios ($rosaryType)")
        if (usedInAnimation) add("Animación")
        if (usedInProcessions) add("Procesiones")
        if (differentUses) add("Diferentes usos")
    }

    fun toSongDraft(): SongDraftState = SongDraftState(
        title = title,
        musicalKey = musicalKey,
        isLiturgical = isLiturgical,
        liturgicalSeason = liturgicalSeason,
        songType = categoryLabel,
        usedInAdoration = usedInAdoration,
        usedInMeditation = usedInMeditation,
        usedInRosary = usedInRosary,
        rosaryType = rosaryType,
        usedInAnimation = usedInAnimation,
        usedInProcessions = usedInProcessions,
        differentUses = differentUses,
        sections = resolveSections()
    )
}

@Immutable
data class SongDraftState(
    val title: String = "Jerusalén Ciudad Santa",
    val musicalKey: String = "G",
    val isLiturgical: Boolean = true,
    val liturgicalSeason: String = "Ordinario",
    val songType: String = "Entrada",
    val usedInAdoration: Boolean = true,
    val usedInMeditation: Boolean = false,
    val usedInRosary: Boolean = false,
    val rosaryType: String = "Difuntos",
    val usedInAnimation: Boolean = false,
    val usedInProcessions: Boolean = true,
    val differentUses: Boolean = false,
    val sections: List<SongSection> = SongMockData.defaultDraftSections
) {
    fun hasValidChordsSyntax(): Boolean =
        sections.all { ChordLineParser.isValidSyntax(it.chordedLyrics) }

    fun firstInvalidChordSectionIndex(): Int =
        sections.indexOfFirst { !ChordLineParser.isValidSyntax(it.chordedLyrics) }

    fun toRepertoireSongItem(id: String): RepertoireSongItem = RepertoireSongItem(
        id = id,
        title = title.trim().ifBlank { "Canto sin título" },
        categoryLabel = if (isLiturgical) songType else "General",
        musicalKey = musicalKey,
        isRecent = true,
        recentLabel = "Ahora",
        isLiturgical = isLiturgical,
        liturgicalSeason = liturgicalSeason,
        usedInAdoration = usedInAdoration,
        usedInMeditation = usedInMeditation,
        usedInRosary = usedInRosary,
        rosaryType = rosaryType,
        usedInAnimation = usedInAnimation,
        usedInProcessions = usedInProcessions,
        differentUses = differentUses,
        customSections = sections
    )
}

object SongDraftHelpers {
    fun insertChordAtSelection(
        value: TextFieldValue,
        chord: String?
    ): TextFieldValue {
        val text = value.text
        val start = minOf(value.selection.start, value.selection.end).coerceIn(0, text.length)
        val end = maxOf(value.selection.start, value.selection.end).coerceIn(0, text.length)
        val insertion = if (chord != null) "[$chord]" else "[]"
        val updatedText = buildString(text.length + insertion.length) {
            append(text.substring(0, start))
            append(insertion)
            append(text.substring(end))
        }
        val nextCursor = if (chord != null) start + insertion.length else start + 1
        return value.copy(
            text = updatedText,
            selection = TextRange(nextCursor)
        )
    }

    fun splitPastedLyrics(
        rawText: String,
        existingCount: Int = 0
    ): List<SongSection> {
        val normalized = rawText.replace("\r\n", "\n").replace("\r", "\n").trim()
        if (normalized.isEmpty()) return emptyList()

        val blocks = normalized
            .split(Regex("\\n\\s*\\n+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        return blocks.mapIndexed { index, blockText ->
            SongSection(
                id = "pasted_${existingCount + index + 1}_${blockText.hashCode()}",
                isChorus = existingCount == 0 && index == 0,
                lyrics = blockText,
                chordedLyrics = blockText
            )
        }
    }

    fun transposeDraft(
        draft: SongDraftState,
        semitones: Int
    ): SongDraftState {
        if (semitones == 0) return draft
        val transposedKey = if (ChordLineParser.isValidChordName(draft.musicalKey)) {
            ChordLineParser.transposeChord(draft.musicalKey, semitones)
        } else {
            draft.musicalKey
        }
        val transposedSections = draft.sections.map { section ->
            section.copy(
                chordedLyrics = ChordLineParser.transposeLine(section.chordedLyrics, semitones)
            )
        }
        return draft.copy(
            musicalKey = transposedKey,
            sections = transposedSections
        )
    }
}

object SongMockData {
    val musicalKeys: List<String> = listOf(
        "G", "C", "D", "E", "A", "F", "Em", "Am", "Dm"
    )

    private val commonFallbackChords: List<String> = listOf(
        "G", "C", "D", "Em", "Am", "Bm", "F", "A", "E", "Dm", "F#m", "B7", "D7", "G7"
    )

    private val chordsByKey: Map<String, List<String>> = mapOf(
        "G" to listOf("G", "C", "D", "Em", "Am", "Bm", "D7"),
        "C" to listOf("C", "F", "G", "Am", "Dm", "Em", "G7"),
        "D" to listOf("D", "G", "A", "Bm", "Em", "F#m", "A7"),
        "E" to listOf("E", "A", "B", "C#m", "F#m", "G#m", "B7"),
        "A" to listOf("A", "D", "E", "F#m", "Bm", "C#m", "E7"),
        "F" to listOf("F", "Bb", "C", "Dm", "Gm", "Am", "C7"),
        "Em" to listOf("Em", "Am", "B7", "G", "D", "C", "F#m"),
        "Am" to listOf("Am", "Dm", "E7", "C", "G", "F", "E"),
        "Dm" to listOf("Dm", "Gm", "A7", "F", "C", "Bb", "A")
    )

    private val majorTemplateFromC: List<String> = listOf("C", "F", "G", "Am", "Dm", "Em", "G7")
    private val minorTemplateFromAm: List<String> = listOf("Am", "Dm", "E7", "C", "G", "F", "E")
    private val rootSemitoneMap: Map<String, Int> = mapOf(
        "C" to 0, "C#" to 1, "Db" to 1, "D" to 2, "D#" to 3, "Eb" to 3,
        "E" to 4, "F" to 5, "F#" to 6, "Gb" to 6, "G" to 7, "G#" to 8,
        "Ab" to 8, "A" to 9, "A#" to 10, "Bb" to 10, "B" to 11
    )

    fun suggestedChordsForKey(key: String): List<String> {
        val trimmedKey = key.trim()
        val primary = chordsByKey[trimmedKey] ?: buildDynamicChordsForKey(trimmedKey)
        return (primary + commonFallbackChords).distinct()
    }

    private fun buildDynamicChordsForKey(key: String): List<String> {
        val match = Regex("^([A-G](?:#|b)?)(m)?$").matchEntire(key) ?: return emptyList()
        val root = match.groupValues[1]
        val isMinor = match.groupValues[2] == "m"
        val targetSemitone = rootSemitoneMap[root] ?: return emptyList()
        return if (isMinor) {
            val offset = targetSemitone - 9 // relative to A (9)
            minorTemplateFromAm.map { ChordLineParser.transposeChord(it, offset) }
        } else {
            val offset = targetSemitone // relative to C (0)
            majorTemplateFromC.map { ChordLineParser.transposeChord(it, offset) }
        }
    }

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

    val repertoireSongs: List<RepertoireSongItem> = listOf(
        RepertoireSongItem(
            id = "jerusalen",
            title = "Jerusalén Ciudad Santa",
            categoryLabel = "Entrada",
            musicalKey = "G",
            isRecent = true,
            recentLabel = "Hoy",
            presentationIndex = 0
        ),
        RepertoireSongItem(
            id = "ya_no_es_pan",
            title = "Ya no es pan y vino",
            categoryLabel = "Comunión",
            musicalKey = "D",
            isRecent = true,
            recentLabel = "Hoy",
            presentationIndex = 8
        ),
        RepertoireSongItem(
            id = "gloria_cielo",
            title = "Gloria a Dios en el Cielo",
            categoryLabel = "Gloria",
            musicalKey = "G",
            isRecent = true,
            recentLabel = "Ayer",
            presentationIndex = 2
        ),
        RepertoireSongItem(
            id = "hemos_entregado",
            title = "Hemos entregado",
            categoryLabel = "Ofertorio",
            musicalKey = "D",
            isRecent = true,
            recentLabel = "Hace 2 días",
            presentationIndex = 4
        ),
        RepertoireSongItem(
            id = "cordero_corrido",
            title = "Cordero Corrido",
            categoryLabel = "Cordero",
            musicalKey = "G",
            isRecent = true,
            recentLabel = "Hace 3 días",
            presentationIndex = 7
        ),
        RepertoireSongItem(
            id = "piedad_em",
            title = "Piedad Em",
            categoryLabel = "Acto Penitencial",
            musicalKey = "Em",
            isRecent = false,
            presentationIndex = 1
        ),
        RepertoireSongItem(
            id = "aleluya_e",
            title = "Aleluya E",
            categoryLabel = "Aleluya",
            musicalKey = "E",
            isRecent = false,
            presentationIndex = 3
        ),
        RepertoireSongItem(
            id = "santo_c",
            title = "Santo en C",
            categoryLabel = "Santo",
            musicalKey = "C",
            isRecent = false,
            presentationIndex = 5
        ),
        RepertoireSongItem(
            id = "padre_nuestro",
            title = "Padre nuestro órgano",
            categoryLabel = "Padre Nuestro",
            musicalKey = "C",
            isRecent = false,
            presentationIndex = 6
        ),
        RepertoireSongItem(
            id = "juntos_hermanos",
            title = "Juntos Como Hermanos",
            categoryLabel = "Entrada",
            musicalKey = "C",
            isRecent = false,
            presentationIndex = 0
        ),
        RepertoireSongItem(
            id = "pescador_hombres",
            title = "Pescador de Hombres",
            categoryLabel = "Comunión",
            musicalKey = "D",
            isRecent = false,
            presentationIndex = 8
        )
    )
}
