package dev.aleosh.repertoire.features.songs.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.core.ui.components.ChordLineParser
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassPillButton
import dev.aleosh.repertoire.core.ui.components.RepertoireGlassVariant
import dev.aleosh.repertoire.core.ui.components.RepertoireTransposeControl

internal object RehearsalStateHelper {
    const val MIN_BPM = 40
    const val MAX_BPM = 200
    const val DEFAULT_BPM = 84

    fun computeTransposedKey(baseKey: String, semitoneOffset: Int): String {
        val cleanKey = baseKey.trim().ifBlank { "G" }
        return if (ChordLineParser.isValidChordName(cleanKey)) {
            ChordLineParser.transposeChord(cleanKey, semitoneOffset)
        } else {
            cleanKey
        }
    }

    fun stepSemitone(currentOffset: Int, delta: Int): Int {
        val next = currentOffset + delta
        return when {
            next > 11 -> 0
            next < -11 -> 0
            else -> next
        }
    }

    fun clampBpm(bpm: Int): Int = bpm.coerceIn(MIN_BPM, MAX_BPM)

    fun extractBaseKeyFromSections(rawLyrics: String): String {
        val parsed = ChordLineParser.parse(rawLyrics)
        return parsed.chords.firstOrNull()?.chord?.let { firstChord ->
            Regex("^([A-G](?:#|b)?m?)").find(firstChord)?.groupValues?.getOrNull(1)
        } ?: "G"
    }
}

/**
 * Support toolbar matching `MODO ENSAYO EQUEMA 01` (`40:2165`) & `MODO ENSAYO CANTO 2` (`40:2249`):
 * `[🔊 Audio]`, `[Metrónomo]`, and `[↓ -½ | Key | ↑ +½]` glass controls.
 */
@Composable
fun RehearsalSupportControlsRow(
    isAudioPlaying: Boolean,
    isMetronomeActive: Boolean,
    currentKeyLabel: String,
    onToggleAudio: () -> Unit,
    onToggleMetronome: () -> Unit,
    onTransposeDown: () -> Unit,
    onTransposeUp: () -> Unit,
    onResetTranspose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RepertoireGlassPillButton(
            onClick = onToggleAudio,
            variant = if (isAudioPlaying) {
                RepertoireGlassVariant.PrimaryPill
            } else {
                RepertoireGlassVariant.Neutral
            },
            height = 40.dp,
            contentPadding = PaddingValues(horizontal = 12.dp)
        ) { contentColor ->
            Icon(
                imageVector = if (isAudioPlaying) Icons.Filled.Pause else Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = "Audio de guía",
                modifier = Modifier.size(16.dp),
                tint = if (isAudioPlaying) contentColor else colors.chordAccent
            )
            Text(
                text = "Audio",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = contentColor
            )
        }

        RepertoireGlassPillButton(
            onClick = onToggleMetronome,
            variant = if (isMetronomeActive) {
                RepertoireGlassVariant.PrimaryPill
            } else {
                RepertoireGlassVariant.Neutral
            },
            height = 40.dp,
            contentPadding = PaddingValues(horizontal = 12.dp)
        ) { contentColor ->
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = "Metrónomo",
                modifier = Modifier.size(16.dp),
                tint = if (isMetronomeActive) contentColor else colors.chordAccent
            )
            Text(
                text = "Metrónomo",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = contentColor
            )
        }

        Spacer(modifier = Modifier.weight(1f, fill = false))

        RepertoireTransposeControl(
            currentKeyLabel = currentKeyLabel,
            onTransposeDown = onTransposeDown,
            onTransposeUp = onTransposeUp,
            onResetKey = onResetTranspose
        )
    }
}

/**
 * Compact expandable audio & metronome live strip shown only while either tool is active.
 */
@Composable
fun RehearsalActiveToolsStrip(
    isAudioPlaying: Boolean,
    audioProgress: Float,
    isMetronomeActive: Boolean,
    bpm: Int,
    beatIndex: Int,
    onToggleAudio: () -> Unit,
    onBpmDecrease: () -> Unit,
    onBpmIncrease: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RepertoireTheme.colors
    val shapes = RepertoireTheme.shapes

    AnimatedVisibility(
        visible = isAudioPlaying || isMetronomeActive,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shapes.control)
                .background(colors.cardSurface)
                .border(RepertoireTheme.dimens.borderThin, colors.borderSubtle, shapes.control)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isAudioPlaying) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable(onClick = onToggleAudio),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isAudioPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = "Pausar audio",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { audioProgress },
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(CircleShape),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = colors.borderStrong,
                        strokeCap = StrokeCap.Round
                    )
                    Text(
                        text = "${(audioProgress * 100).toInt()}%",
                        style = RepertoireTheme.typography.codeHash,
                        color = colors.textSecondary
                    )
                }
            }

            if (isMetronomeActive) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        repeat(4) { beat ->
                            val isActiveBeat = beat == beatIndex
                            val dotColor by animateColorAsState(
                                targetValue = if (isActiveBeat) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    colors.borderStrong
                                },
                                animationSpec = tween(90),
                                label = "metronome beat dot"
                            )
                            Box(
                                modifier = Modifier
                                    .size(if (beat == 0) 10.dp else 8.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                        }
                        Text(
                            text = "$bpm BPM",
                            modifier = Modifier.padding(start = 6.dp),
                            style = RepertoireTheme.typography.keyBadge.copy(fontSize = 12.sp),
                            color = colors.textPrimary
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BpmStepChip(
                            icon = Icons.Rounded.Remove,
                            contentDescription = "Bajar BPM",
                            onClick = onBpmDecrease
                        )
                        BpmStepChip(
                            icon = Icons.Rounded.Add,
                            contentDescription = "Subir BPM",
                            onClick = onBpmIncrease
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BpmStepChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    val colors = RepertoireTheme.colors

    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(colors.inputSurface)
            .border(1.dp, colors.borderSubtle, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(15.dp),
            tint = colors.textPrimary
        )
    }
}
