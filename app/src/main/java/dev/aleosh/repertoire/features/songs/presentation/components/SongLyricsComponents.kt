package dev.aleosh.repertoire.features.songs.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aleosh.repertoire.core.ui.components.RepertoireCheckboxRow
import dev.aleosh.repertoire.core.ui.components.RepertoireOutlinedTextField
import dev.aleosh.repertoire.core.ui.components.RepertoirePrimaryButton
import dev.aleosh.repertoire.features.songs.presentation.model.SongSection

@Composable
fun SavedLyricSectionItem(
    section: SongSection,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = section.lyrics,
            modifier = Modifier.padding(horizontal = 12.dp),
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            fontWeight = if (section.isChorus) FontWeight.Bold else FontWeight.Normal
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onEditClick)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (section.isChorus) "Editar coro" else "Editar estrofa",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun LyricEditorBlock(
    draftText: String,
    onDraftTextChange: (String) -> Unit,
    isVerse: Boolean,
    onIsVerseChange: (Boolean) -> Unit,
    isEditingExisting: Boolean,
    onSaveSectionClick: () -> Unit,
    onStartNewSectionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        RepertoireOutlinedTextField(
            label = "Ingresa letra",
            value = draftText,
            onValueChange = onDraftTextChange,
            placeholder = "Escribe aquí las líneas del coro o estrofa",
            singleLine = false,
            minHeight = 112.dp,
            fontSize = 13.sp,
            lineHeight = 18.sp
        )
        RepertoireCheckboxRow(
            label = "Estrofa",
            checked = isVerse,
            onCheckedChange = onIsVerseChange
        )
        RepertoirePrimaryButton(
            text = if (isEditingExisting) "Actualizar" else "Guardar",
            onClick = onSaveSectionClick,
            modifier = Modifier.width(172.dp)
        )
        RepertoireOutlinedTextField(
            label = "Ingresa letra",
            value = "",
            onValueChange = {},
            placeholder = "Coro o estrofa",
            enabled = false,
            onDisabledClick = onStartNewSectionClick,
            modifier = Modifier.padding(top = 18.dp)
        )
    }
}
