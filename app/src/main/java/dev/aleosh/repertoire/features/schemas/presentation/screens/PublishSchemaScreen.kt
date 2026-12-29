package dev.aleosh.repertoire.features.schemas.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireBackgroundBox
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireBackTopBar
import dev.aleosh.repertoire.core.ui.components.RepertoireGroupedListCard
import dev.aleosh.repertoire.core.ui.components.RepertoireListRowDivider
import dev.aleosh.repertoire.core.ui.components.RepertoireListSectionHeader
import dev.aleosh.repertoire.core.ui.components.RepertoirePrimaryButton
import dev.aleosh.repertoire.core.ui.components.SchemaSongListRow
import dev.aleosh.repertoire.features.schemas.presentation.components.MusicalPublishingOverlay
import dev.aleosh.repertoire.features.schemas.presentation.components.SchemaNameInputField
import dev.aleosh.repertoire.features.schemas.presentation.components.SchemaTemplateSelectorRow
import dev.aleosh.repertoire.features.schemas.presentation.model.SchemaMockData
import dev.aleosh.repertoire.features.schemas.presentation.model.SchemaSongSlot

@Composable
fun PublishSchemaScreen(
    selectedTemplateName: String,
    schemaName: String,
    slots: List<SchemaSongSlot>,
    onTemplateSelected: (String) -> Unit,
    onSchemaNameChange: (String) -> Unit,
    onAddSlotClick: () -> Unit,
    onBackClick: () -> Unit,
    onSlotClick: (slotIndex: Int) -> Unit,
    onPublishComplete: () -> Unit
) {
    val dimens = RepertoireTheme.dimens
    val focusManager = LocalFocusManager.current
    val isCompactPhone = LocalConfiguration.current.screenWidthDp < 600
    val footerPadding = if (isCompactPhone) 16.dp else dimens.screenHorizontal

    var isPublishing by remember { mutableStateOf(false) }
    var showNameError by rememberSaveable { mutableStateOf(false) }

    val isWeeklyTemplate = selectedTemplateName.equals(
        SchemaMockData.WEEKLY_TEMPLATE_NAME,
        ignoreCase = true
    )

    RepertoireBackgroundBox(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = dimens.contentMaxWidth)
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = dimens.screenHorizontal, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                RepertoireBackTopBar(
                    title = "Publicar esquema",
                    onBackClick = onBackClick
                )

                SchemaTemplateSelectorRow(
                    selectedTemplateName = selectedTemplateName,
                    templateNames = SchemaMockData.templates.map { it.name },
                    onTemplateSelected = { template ->
                        onTemplateSelected(template)
                        if (template.equals(SchemaMockData.WEEKLY_TEMPLATE_NAME, ignoreCase = true)) {
                            showNameError = false
                        }
                    },
                    onAddSlotClick = onAddSlotClick
                )

                // Si se selecciona "Esquema Semanal", el campo de nombre desaparece
                AnimatedVisibility(
                    visible = !isWeeklyTemplate,
                    enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                    exit = shrinkVertically(tween(200)) + fadeOut(tween(140))
                ) {
                    SchemaNameInputField(
                        value = schemaName,
                        onValueChange = {
                            onSchemaNameChange(it)
                            if (it.isNotBlank()) showNameError = false
                        },
                        showError = showNameError
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RepertoireListSectionHeader(
                        title = "Cantos del esquema",
                        countLabel = "${slots.size} ${if (slots.size == 1) "momento" else "momentos"}"
                    )

                    RepertoireGroupedListCard {
                        slots.forEachIndexed { index, slot ->
                            key(slot.id) {
                                SchemaSongListRow(
                                    momentLabel = slot.momentTitle,
                                    songTitle = slot.songTitle,
                                    onClick = { onSlotClick(index) }
                                )
                                if (index < slots.lastIndex) {
                                    RepertoireListRowDivider()
                                }
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .widthIn(max = dimens.contentMaxWidth)
                    .fillMaxWidth()
                    .padding(horizontal = footerPadding, vertical = 12.dp)
            ) {
                RepertoirePrimaryButton(
                    text = "Publicar",
                    onClick = {
                        focusManager.clearFocus()
                        if (!isWeeklyTemplate && schemaName.isBlank()) {
                            showNameError = true
                        } else {
                            isPublishing = true
                        }
                    }
                )
            }
        }

        if (isPublishing) {
            MusicalPublishingOverlay(
                onPublishFinished = {
                    isPublishing = false
                    onPublishComplete()
                }
            )
        }
    }
}

@Preview(name = "PUBLICAR ESQUEMA 01", showBackground = true, widthDp = 430, heightDp = 932)
@Composable
private fun PublishSchemaScreenPreview() {
    RepertoireTheme {
        PublishSchemaScreen(
            selectedTemplateName = SchemaMockData.templates.first().name,
            schemaName = "Misa Domingo de Adviento",
            slots = SchemaMockData.templates.first().slots,
            onTemplateSelected = {},
            onSchemaNameChange = {},
            onAddSlotClick = {},
            onBackClick = {},
            onSlotClick = {},
            onPublishComplete = {}
        )
    }
}
