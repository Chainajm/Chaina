package com.example.game

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class MatchSoundEngine(context: Context) {
    private var toneGen: ToneGenerator? = null
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    init {
        runCatching {
            toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 55)
        }
    }

    fun playKick(enabled: Boolean, power: Float = 0.5f) {
        if (!enabled) return
        val tone = if (power > 0.72f) ToneGenerator.TONE_DTMF_0 else ToneGenerator.TONE_PROP_BEEP
        runCatching { toneGen?.startTone(tone, (45 + power * 40).toInt()) }
    }

    fun playPass(enabled: Boolean) {
        if (!enabled) return
        runCatching { toneGen?.startTone(ToneGenerator.TONE_PROP_ACK, 38) }
    }

    fun playWhistle(enabled: Boolean) {
        if (!enabled) return
        runCatching { toneGen?.startTone(ToneGenerator.TONE_SUP_PIP, 220) }
    }

    fun playGoal(enabled: Boolean) {
        if (!enabled) return
        runCatching { toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP2, 360) }
    }

    fun playPostClang(enabled: Boolean) {
        if (!enabled) return
        runCatching { toneGen?.startTone(ToneGenerator.TONE_DTMF_D, 140) }
    }

    fun vibrate(enabled: Boolean, durationMs: Long = 30L) {
        if (!enabled) return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        }
    }

    fun release() {
        runCatching { toneGen?.release() }
        toneGen = null
    }
}
