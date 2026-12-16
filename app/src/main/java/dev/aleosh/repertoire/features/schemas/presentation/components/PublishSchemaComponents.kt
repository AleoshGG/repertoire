package dev.aleosh.repertoire.features.schemas.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aleosh.repertoire.R
import dev.aleosh.repertoire.core.ui.components.RepertoireImageActionButton
import dev.aleosh.repertoire.core.ui.components.RepertoireSelectField

@Composable
fun SchemaTemplateSelectorRow(
    selectedTemplateName: String,
    templateNames: List<String>,
    onTemplateSelected: (String) -> Unit,
    onAddSlotClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        RepertoireSelectField(
            label = "Selecciona una plantilla",
            selectedValue = selectedTemplateName,
            options = templateNames,
            onOptionSelected = onTemplateSelected,
            modifier = Modifier.weight(1f)
        )
        IconButton(
            onClick = onAddSlotClick,
            modifier = Modifier
                .padding(bottom = 0.dp)
                .size(44.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Agregar momento al esquema",
                modifier = Modifier.size(34.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun PublishSchemaButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    RepertoireImageActionButton(
        text = "Publicar",
        imageRes = R.drawable.home_option_03,
        onClick = onClick,
        modifier = modifier,
        textFontSize = 26.sp,
        scrimAlpha = 0.3f
    )
}
