package dev.aleosh.repertoire.features.schemas.presentation.model

import androidx.compose.runtime.Immutable

@Immutable
data class SchemaSongSlot(
    val id: String,
    val momentTitle: String,
    val songTitle: String,
    val presentationIndex: Int = 0
)

@Immutable
data class SchemaTemplate(
    val id: String,
    val name: String,
    val slots: List<SchemaSongSlot>
)

@Immutable
data class CatalogSong(
    val id: String,
    val title: String,
    val momentCategory: String,
    val presentationIndex: Int = 0
)

enum class SchemaFilter(val label: String) {
    All("Todos"),
    Recent("Recientes"),
    ToRehearse("Por Ensayar")
}

@Immutable
data class PublishedSchemaItem(
    val id: String,
    val name: String,
    val templateName: String,
    val slots: List<SchemaSongSlot>,
    val isRecent: Boolean,
    val recentLabel: String? = null,
    val needsRehearsal: Boolean = false,
    val rehearsalLabel: String? = null
)

object SchemaMockData {
    const val WEEKLY_TEMPLATE_NAME = "Esquema Semanal"

    val weeklySchemaSongs: List<SchemaSongSlot> = listOf(
        SchemaSongSlot("entrada", "Entrada", "Jerusalén Ciudad Santa", 0),
        SchemaSongSlot("acto_penitencial", "Acto Penitencial", "Piedad Em", 1),
        SchemaSongSlot("gloria", "Gloria", "Gloria a Dios en el Cielo", 2),
        SchemaSongSlot("aleluya", "Aleluya", "Aleluya E", 3),
        SchemaSongSlot("ofertorio", "Ofertorio", "Hemos entregado", 4),
        SchemaSongSlot("santo", "Santo", "Santo en C", 5),
        SchemaSongSlot("padre_nuestro", "Padre Nuestro", "Padre nuestro órgano", 6),
        SchemaSongSlot("cordero", "Cordero", "Cordero Corrido", 7),
        SchemaSongSlot("comunion", "Comunión", "Ya no es pan y vino", 8)
    )

    val templates: List<SchemaTemplate> = listOf(
        SchemaTemplate(
            id = "misa",
            name = "Esquema de misa",
            slots = weeklySchemaSongs.take(7)
        ),
        SchemaTemplate(
            id = "esquema_semanal",
            name = WEEKLY_TEMPLATE_NAME,
            slots = weeklySchemaSongs
        ),
        SchemaTemplate(
            id = "rosario",
            name = "Esquema de Rosario",
            slots = listOf(
                SchemaSongSlot("inicio_rosario", "Inicio", "Ven Espíritu Santo", 0),
                SchemaSongSlot("misterio_1", "1er Misterio", "Ave María de Fátima", 1),
                SchemaSongSlot("misterio_2", "2do Misterio", "Junto a ti María", 2),
                SchemaSongSlot("misterio_3", "3er Misterio", "Santa María del Camino", 3),
                SchemaSongSlot("despedida", "Despedida", "Salve Regina", 4)
            )
        ),
        SchemaTemplate(
            id = "hora_santa",
            name = "Hora Santa",
            slots = listOf(
                SchemaSongSlot("exposicion", "Exposición", "Cantemos al Amor de los Amores", 0),
                SchemaSongSlot("adoracion", "Adoración", "Renuévame", 1),
                SchemaSongSlot("meditacion", "Meditación", "Nadie te ama como yo", 2),
                SchemaSongSlot("bendicion", "Bendición", "Bendito, Bendito", 3)
            )
        )
    )

    val publishedSchemas: List<PublishedSchemaItem> = listOf(
        PublishedSchemaItem(
            id = "pub_semanal",
            name = WEEKLY_TEMPLATE_NAME,
            templateName = WEEKLY_TEMPLATE_NAME,
            slots = weeklySchemaSongs,
            isRecent = true,
            recentLabel = "Hoy",
            needsRehearsal = true,
            rehearsalLabel = "Domingo 10:00 AM"
        ),
        PublishedSchemaItem(
            id = "pub_adviento",
            name = "Misa Primer Domingo de Adviento",
            templateName = "Esquema de misa",
            slots = weeklySchemaSongs.take(7),
            isRecent = true,
            recentLabel = "Ayer",
            needsRehearsal = true,
            rehearsalLabel = "Próximo domingo"
        ),
        PublishedSchemaItem(
            id = "pub_hora_santa",
            name = "Hora Santa Jueves Eucarístico",
            templateName = "Hora Santa",
            slots = templates[3].slots,
            isRecent = true,
            recentLabel = "Hace 3 días",
            needsRehearsal = true,
            rehearsalLabel = "Jueves 7:00 PM"
        ),
        PublishedSchemaItem(
            id = "pub_navidad",
            name = "Misa de Nochebuena",
            templateName = "Esquema de misa",
            slots = weeklySchemaSongs.take(7),
            isRecent = false,
            needsRehearsal = false
        ),
        PublishedSchemaItem(
            id = "pub_difuntos",
            name = "Rosario de Difuntos",
            templateName = "Esquema de Rosario",
            slots = templates[2].slots,
            isRecent = false,
            needsRehearsal = false
        )
    )

    val catalogSongs: List<CatalogSong> = listOf(
        CatalogSong("1", "Jerusalén Ciudad Santa", "Entrada", 0),
        CatalogSong("2", "Juntos Como Hermanos", "Entrada", 0),
        CatalogSong("3", "Vienen con Alegría", "Entrada", 0),
        CatalogSong("4", "Piedad Em", "Acto Penitencial", 1),
        CatalogSong("5", "Señor Ten Piedad (G)", "Acto Penitencial", 1),
        CatalogSong("6", "Gloria a Dios en el Cielo", "Gloria", 2),
        CatalogSong("7", "Gloria Giombini", "Gloria", 2),
        CatalogSong("8", "Aleluya E", "Aleluya", 3),
        CatalogSong("9", "Busca Primero", "Aleluya", 3),
        CatalogSong("10", "Hemos entregado", "Ofertorio", 4),
        CatalogSong("11", "Te Presentamos el Vino y el Pan", "Ofertorio", 4),
        CatalogSong("12", "Santo en C", "Santo", 5),
        CatalogSong("13", "Santo Solemne", "Santo", 5),
        CatalogSong("14", "Padre nuestro órgano", "Padre Nuestro", 6),
        CatalogSong("15", "Cordero Corrido", "Cordero", 7),
        CatalogSong("16", "Ya no es pan y vino", "Comunión", 8),
        CatalogSong("17", "Pescador de Hombres", "Comunión", 8)
    )
}
