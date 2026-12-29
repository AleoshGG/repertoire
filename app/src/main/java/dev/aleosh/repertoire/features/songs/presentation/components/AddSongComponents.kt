package dev.aleosh.repertoire.features.songs.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.CenterFocusWeak
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aleosh.repertoire.R
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.RepertoireOutlinedTextField

enum class AddSongMethod(
    val label: String,
    @param:DrawableRes val backgroundRes: Int,
    val icon: ImageVector
) {
    Scan(
        label = "Escaneo",
        backgroundRes = R.drawable.add_song_01,
        icon = Icons.Filled.CenterFocusWeak
    ),
    Link(
        label = "Link",
        backgroundRes = R.drawable.add_song_02,
        icon = Icons.Filled.Link
    ),
    YouTube(
        label = "YouTube",
        backgroundRes = R.drawable.add_song_03,
        icon = Icons.Filled.PlayArrow
    ),
    Text(
        label = "Texto",
        backgroundRes = R.drawable.add_song_04,
        icon = Icons.AutoMirrored.Filled.Article
    )
}

/**
 * Centered 2x2 Windows-style frosted glass grid matching `AGREGAR CANTO 01` (`40:2362`).
 */
@Composable
fun AddSongMethodGrid(
    onMethodClick: (AddSongMethod) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AddSongGlassTile(
                method = AddSongMethod.Scan,
                onClick = { onMethodClick(AddSongMethod.Scan) },
                modifier = Modifier.weight(1f)
            )
            AddSongGlassTile(
                method = AddSongMethod.Link,
                onClick = { onMethodClick(AddSongMethod.Link) },
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AddSongGlassTile(
                method = AddSongMethod.YouTube,
                onClick = { onMethodClick(AddSongMethod.YouTube) },
                modifier = Modifier.weight(1f)
            )
            AddSongGlassTile(
                method = AddSongMethod.Text,
                onClick = { onMethodClick(AddSongMethod.Text) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AddSongGlassTile(
    method: AddSongMethod,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glassNeutral = RepertoireTheme.glass.neutral
    val tileShape = RoundedCornerShape(20.dp)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(tileShape)
            .border(glassNeutral.borderWidth, glassNeutral.borderBrush(), tileShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = method.backgroundRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Subtle glass sheen + dark scrim for crisp foreground legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x52120E1A),
                            Color(0xA60E0D15)
                        )
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(Color(0xC214131A))
                    .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = method.icon,
                    contentDescription = method.label,
                    modifier = Modifier.size(24.dp),
                    tint = Color.White
                )
            }

            Text(
                text = method.label,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )
        }
    }
}

/**
 * Quick import modal for Link / YouTube / Escaneo so every tile leads smoothly into the Step 1 editor.
 */
@Composable
fun AddSongQuickImportDialog(
    method: AddSongMethod,
    onDismiss: () -> Unit,
    onConfirmImport: (String) -> Unit
) {
    val colors = RepertoireTheme.colors
    var inputValue by remember { mutableStateOf("") }

    val (title, subtitle, placeholder, confirmText) = when (method) {
        AddSongMethod.Scan -> Quadruple(
            "Escanear partitura o letra",
            "Simula la captura OCR de una hoja impresa para abrirla directamente en el editor.",
            "Nombre opcional del canto...",
            "Abrir en editor"
        )
        AddSongMethod.Link -> Quadruple(
            "Importar desde enlace",
            "Pega la URL del canto para extraer letra y acordes en el editor.",
            "https://acordes.ejemplo.com/canto",
            "Importar"
        )
        AddSongMethod.YouTube -> Quadruple(
            "Importar desde YouTube",
            "Pega el enlace del video para vincular audio de referencia y abrir el editor.",
            "https://youtube.com/watch?v=...",
            "Continuar"
        )
        AddSongMethod.Text -> Quadruple("", "", "", "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardSurfaceSolid,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
                RepertoireOutlinedTextField(
                    value = inputValue,
                    onValueChange = { inputValue = it },
                    placeholder = placeholder
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirmImport(inputValue.trim()) }) {
                Text(
                    text = confirmText,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancelar",
                    color = colors.textSecondary
                )
            }
        }
    )
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
