package dev.aleosh.repertoire.features.schemas.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.rememberPopSoundPlayer
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun MusicalPublishingOverlay(
    onPublishFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isCompleted by remember { mutableStateOf(false) }
    val playPopSound = rememberPopSoundPlayer()

    LaunchedEffect(Unit) {
        delay(1500)
        isCompleted = true
        playPopSound()
        delay(650)
        onPublishFinished()
    }

    val colors = RepertoireTheme.colors

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.backgroundBase.copy(alpha = 0.86f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(colors.cardSurfaceSolid)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(22.dp)
                )
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AnimatedContent(
                targetState = isCompleted,
                transitionSpec = {
                    (fadeIn(tween(220)) + scaleIn(initialScale = 0.85f, animationSpec = tween(220)))
                        .togetherWith(
                            fadeOut(tween(180)) + scaleOut(targetScale = 0.85f, animationSpec = tween(180))
                        )
                },
                label = "musical publishing state"
            ) { done ->
                if (!done) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AnimatedMusicalNotesLoader()
                        Text(
                            text = "Publicando esquema...",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Preparando tus cantos para la celebración",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(32.dp),
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Text(
                            text = "¡Esquema publicado!",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Volviendo al inicio...",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedMusicalNotesLoader(
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val softPinkNoteColor = RepertoireTheme.colors.sparkHighlight
    val infiniteTransition = rememberInfiniteTransition(label = "musical notes loader")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "notes wave phase"
    )

    Canvas(
        modifier = modifier
            .width(196.dp)
            .height(82.dp)
    ) {
        // Sutiles líneas de pentagrama de fondo
        val staffColor = Color.White.copy(alpha = 0.08f)
        val staffTop = size.height * 0.28f
        val staffSpacing = size.height * 0.13f
        for (lineIndex in 0 until 4) {
            val y = staffTop + lineIndex * staffSpacing
            drawLine(
                color = staffColor,
                start = Offset(6.dp.toPx(), y),
                end = Offset(size.width - 6.dp.toPx(), y),
                strokeWidth = 1.dp.toPx()
            )
        }

        val noteCentersX = listOf(
            size.width * 0.16f,
            size.width * 0.39f,
            size.width * 0.63f,
            size.width * 0.85f
        )
        val bounceAmplitude = 11.dp.toPx()
        val baseY = size.height * 0.68f

        noteCentersX.forEachIndexed { index, cx ->
            val notePhase = phase - index * 0.9f
            val wave = sin(notePhase.toDouble()).toFloat()
            val yOffset = -wave * bounceAmplitude
            val tiltDegrees = wave * 9f
            val noteAlpha = 0.58f + 0.42f * ((wave + 1f) / 2f)
            val noteColor = if (index % 2 == 0) {
                primaryColor.copy(alpha = noteAlpha)
            } else {
                softPinkNoteColor.copy(alpha = noteAlpha)
            }

            withTransform({
                translate(left = cx, top = baseY + yOffset)
                rotate(degrees = tiltDegrees, pivot = Offset.Zero)
            }) {
                when (index) {
                    0, 2 -> drawSingleEighthNote(color = noteColor)
                    1 -> drawBeamedEighthNotes(color = noteColor)
                    else -> drawQuarterNote(color = noteColor)
                }
            }
        }
    }
}

private fun DrawScope.drawSingleEighthNote(color: Color) {
    val headW = 11.dp.toPx()
    val headH = 8.dp.toPx()
    val stemHeight = 25.dp.toPx()
    val stemWidth = 2.4.dp.toPx()

    // Cabeza ovalada inclinada
    withTransform({
        rotate(degrees = -22f, pivot = Offset.Zero)
    }) {
        drawOval(
            color = color,
            topLeft = Offset(-headW / 2f, -headH / 2f),
            size = Size(headW, headH)
        )
    }

    // Plica vertical
    val stemX = headW * 0.38f
    drawLine(
        color = color,
        start = Offset(stemX, -1.dp.toPx()),
        end = Offset(stemX, -stemHeight),
        strokeWidth = stemWidth,
        cap = StrokeCap.Round
    )

    // Corchete curvo (corchea)
    val flagPath = Path().apply {
        moveTo(stemX, -stemHeight)
        cubicTo(
            stemX + 9.dp.toPx(), -stemHeight + 3.dp.toPx(),
            stemX + 11.dp.toPx(), -stemHeight + 11.dp.toPx(),
            stemX + 4.dp.toPx(), -stemHeight + 16.dp.toPx()
        )
    }
    drawPath(
        path = flagPath,
        color = color,
        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawBeamedEighthNotes(color: Color) {
    val headW = 10.dp.toPx()
    val headH = 7.5.dp.toPx()
    val gap = 15.dp.toPx()
    val leftX = -gap / 2f
    val rightX = gap / 2f
    val stemHeight = 24.dp.toPx()
    val stemWidth = 2.3.dp.toPx()

    // Dos cabezas ovaladas
    listOf(leftX to 1.dp.toPx(), rightX to -2.dp.toPx()).forEach { (nx, ny) ->
        withTransform({
            translate(left = nx, top = ny)
            rotate(degrees = -22f, pivot = Offset.Zero)
        }) {
            drawOval(
                color = color,
                topLeft = Offset(-headW / 2f, -headH / 2f),
                size = Size(headW, headH)
            )
        }
    }

    val stemLeftX = leftX + headW * 0.36f
    val stemRightX = rightX + headW * 0.36f
    val topLeftY = -stemHeight + 2.dp.toPx()
    val topRightY = -stemHeight - 2.dp.toPx()

    drawLine(
        color = color,
        start = Offset(stemLeftX, 0f),
        end = Offset(stemLeftX, topLeftY),
        strokeWidth = stemWidth,
        cap = StrokeCap.Round
    )
    drawLine(
        color = color,
        start = Offset(stemRightX, -3.dp.toPx()),
        end = Offset(stemRightX, topRightY),
        strokeWidth = stemWidth,
        cap = StrokeCap.Round
    )

    // Barra superior uniendo las dos corcheas
    drawLine(
        color = color,
        start = Offset(stemLeftX, topLeftY),
        end = Offset(stemRightX, topRightY),
        strokeWidth = 3.8.dp.toPx(),
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawQuarterNote(color: Color) {
    val headW = 11.dp.toPx()
    val headH = 8.dp.toPx()
    val stemHeight = 24.dp.toPx()
    val stemWidth = 2.4.dp.toPx()

    withTransform({
        rotate(degrees = -22f, pivot = Offset.Zero)
    }) {
        drawOval(
            color = color,
            topLeft = Offset(-headW / 2f, -headH / 2f),
            size = Size(headW, headH)
        )
    }

    val stemX = headW * 0.38f
    drawLine(
        color = color,
        start = Offset(stemX, -1.dp.toPx()),
        end = Offset(stemX, -stemHeight),
        strokeWidth = stemWidth,
        cap = StrokeCap.Round
    )
}
