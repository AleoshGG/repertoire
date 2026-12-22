package dev.aleosh.repertoire.features.songs.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireBackgroundBox
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireBackTopBar
import dev.aleosh.repertoire.features.songs.presentation.components.AddSongMethod
import dev.aleosh.repertoire.features.songs.presentation.components.AddSongMethodGrid
import dev.aleosh.repertoire.features.songs.presentation.components.AddSongQuickImportDialog

/**
 * Entry hub matching `AGREGAR CANTO 01` (`40:2362`):
 * centered 2x2 glass tiles (Escaneo, Link, YouTube, Texto) + discreet underlined Cancelar.
 */
@Composable
fun AddSongScreen(
    onBackClick: () -> Unit,
    onStartBlankTextSong: () -> Unit,
    onImportSongMethod: (method: AddSongMethod, sourceInput: String) -> Unit = { _, _ -> onStartBlankTextSong() }
) {
    val colors = RepertoireTheme.colors
    val dimens = RepertoireTheme.dimens
    var pendingImportMethod by remember { mutableStateOf<AddSongMethod?>(null) }

    pendingImportMethod?.let { method ->
        AddSongQuickImportDialog(
            method = method,
            onDismiss = { pendingImportMethod = null },
            onConfirmImport = { source ->
                pendingImportMethod = null
                onImportSongMethod(method, source)
            }
        )
    }

    RepertoireBackgroundBox(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = dimens.screenHorizontal, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = dimens.contentMaxWidth)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                RepertoireBackTopBar(
                    title = "Agregar canto nuevo",
                    onBackClick = onBackClick
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    AddSongMethodGrid(
                        onMethodClick = { method ->
                            if (method == AddSongMethod.Text) {
                                onStartBlankTextSong()
                            } else {
                                pendingImportMethod = method
                            }
                        }
                    )
                }

                Text(
                    text = "Cancelar",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Medium,
                        textDecoration = TextDecoration.Underline
                    ),
                    color = colors.textSecondary,
                    modifier = Modifier
                        .padding(bottom = 12.dp)
                        .clip(RepertoireTheme.shapes.badge)
                        .clickable(onClick = onBackClick)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Preview(name = "AGREGAR CANTO 01", showBackground = true, widthDp = 430, heightDp = 932)
@Composable
private fun AddSongScreenPreview() {
    RepertoireTheme {
        AddSongScreen(
            onBackClick = {},
            onStartBlankTextSong = {}
        )
    }
}
