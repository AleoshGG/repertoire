package dev.aleosh.repertoire.core.ui.components

import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import dev.aleosh.repertoire.R

@Composable
fun rememberPopSoundPlayer(volume: Float = 0.6f): () -> Unit {
    if (LocalInspectionMode.current) {
        return {}
    }

    val context = LocalContext.current
    var isLoaded by remember { mutableStateOf(false) }

    val soundPool = remember {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        SoundPool.Builder()
            .setMaxStreams(2)
            .setAudioAttributes(attributes)
            .build()
    }

    val soundId = remember(soundPool) {
        soundPool.setOnLoadCompleteListener { _, _, status ->
            if (status == 0) {
                isLoaded = true
            }
        }
        soundPool.load(context, R.raw.pop_select, 1)
    }

    DisposableEffect(soundPool) {
        onDispose {
            soundPool.release()
        }
    }

    return remember(soundPool, soundId, volume) {
        {
            if (isLoaded) {
                soundPool.play(soundId, volume, volume, 1, 0, 1.0f)
            }
        }
    }
}
