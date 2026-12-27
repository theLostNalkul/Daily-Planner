package com.momentum.core.designsystem.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import com.momentum.core.designsystem.R

enum class MomentumSfx(val label: String) {
    UI_CLICK("1 · Click"),
    TASK_COMPLETE("2 · Task complete"),
    PROCESS_DONE("3 · Process done (Water)"),
    NOTIFICATION_CHIME("4 · Notification chime"),
}

class MomentumSoundEngine(context: Context) {
    private val appContext = context.applicationContext
    private val soundPool: SoundPool
    private val loadedIds = mutableMapOf<MomentumSfx, Int>()
    private val readyIds = mutableSetOf<Int>()

    @Volatile
    var enabled: Boolean = true

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(attrs)
            .build()
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                synchronized(readyIds) { readyIds.add(sampleId) }
            }
        }
        loadedIds[MomentumSfx.UI_CLICK] = soundPool.load(appContext, R.raw.sfx_check_complete, 1)
        loadedIds[MomentumSfx.TASK_COMPLETE] = soundPool.load(appContext, R.raw.sfx_water_pop, 1)
        loadedIds[MomentumSfx.PROCESS_DONE] = soundPool.load(appContext, R.raw.sfx_ui_tap, 1)
        loadedIds[MomentumSfx.NOTIFICATION_CHIME] = soundPool.load(appContext, R.raw.sfx_goal_chime, 1)
    }

    fun play(sfx: MomentumSfx, volume: Float = 0.85f, ignoreEnabled: Boolean = false) {
        if (!ignoreEnabled && !enabled) return
        val id = loadedIds[sfx] ?: return
        val isReady = synchronized(readyIds) { id in readyIds }
        if (!isReady) return
        val v = volume.coerceIn(0f, 1f)
        soundPool.play(id, v, v, 1, 0, 1f)
    }

    fun release() {
        soundPool.release()
    }
}

val LocalMomentumSounds = staticCompositionLocalOf<MomentumSoundEngine?> { null }

@Composable
fun rememberMomentumSoundEngine(enabled: Boolean): MomentumSoundEngine {
    val context = LocalContext.current
    val engine = remember(context.applicationContext) { MomentumSoundEngine(context) }
    engine.enabled = enabled
    DisposableEffect(engine) {
        onDispose { engine.release() }
    }
    return engine
}
