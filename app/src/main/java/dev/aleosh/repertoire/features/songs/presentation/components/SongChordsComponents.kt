package dev.aleosh.repertoire.features.songs.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aleosh.repertoire.core.ui.components.ChordLyricLine
import dev.aleosh.repertoire.core.ui.components.RepertoireOutlinedTextField
import dev.aleosh.repertoire.core.ui.components.RepertoirePrimaryButton

@Composable
fun ChordSyntaxGuideSection(
    isExpanded: Boolean,
    onToggleExpanded: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Sintaxis correcta, ejemplo:",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
                Text(
                    text = "J[G]erusalén[D] c[C]iudad santa[G]",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
                Text(
                    text = "Resultado:",
                    modifier = Modifier.padding(top = 4.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom
                ) {
                    ChordLyricLine(
                        rawLine = "J[G]erusal[D]én c[C]iudad santa[G]",
                        isChorus = true,
                        fontSize = 18.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Ocultar",
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .clickable(onClick = onToggleExpanded)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp,
                        textDecoration = TextDecoration.Underline
                    )
                }
            }
        }

        if (!isExpanded) {
            Text(
                text = "Mostrar ejemplo de sintaxis",
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable(onClick = onToggleExpanded)
                    .padding(vertical = 4.dp),
                color = MaterialTheme.colorScheme.primary,
                fontSize = 12.sp,
                textDecoration = TextDecoration.Underline
            )
        }
    }
}

@Composable
fun ChordEditorSection(
    chordedText: String,
    onChordedTextChange: (String) -> Unit,
    isSyntaxValid: Boolean,
    nextButtonLabel: String,
    onNextSectionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RepertoireOutlinedTextField(
            label = "Ingresa acordes",
            value = chordedText,
            onValueChange = onChordedTextChange,
            placeholder = "J[G]erusal[D]én c[C]iudad Santa[G]",
            singleLine = false,
            minHeight = 116.dp,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            trailingContent = {
                Icon(
                    imageVector = if (isSyntaxValid) {
                        Icons.Outlined.CheckCircle
                    } else {
                        Icons.Outlined.ErrorOutline
                    },
                    contentDescription = if (isSyntaxValid) {
                        "Sintaxis de acordes válida"
                    } else {
                        "Sintaxis de acordes incompleta"
                    },
                    modifier = Modifier.size(20.dp),
                    tint = if (isSyntaxValid) {
                        SyntaxValidBlue
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                )
            }
        )
        RepertoirePrimaryButton(
            text = nextButtonLabel,
            showArrow = true,
            onClick = onNextSectionClick,
            modifier = Modifier.width(172.dp)
        )
    }
}

@Composable
fun ChordLivePreviewSection(
    rawText: String,
    isChorus: Boolean,
    modifier: Modifier = Modifier
) {
    val lines = rawText.lines().filter { it.isNotBlank() }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Vista previa",
            color = MaterialTheme.colorScheme.primary,
            fontSize = 12.sp,
            textDecoration = TextDecoration.Underline
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            lines.forEach { line ->
                ChordLyricLine(
                    rawLine = line,
                    isChorus = isChorus,
                    fontSize = 18.sp
                )
            }
        }
    }
}

private val SyntaxValidBlue = Color(0xFF2196F3)
