package com.example.ludo16.audio

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.ludo16.engine.GameEvent

class SoundHapticManager(context: Context) {
    private val toneGen = runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 75) }.getOrNull()
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    var soundEnabled = true
    var hapticsEnabled = true

    fun triggerForEvent(event: GameEvent) {
        when (event) {
            GameEvent.DICE_ROLLED -> {
                playTone(ToneGenerator.TONE_PROP_BEEP, 45)
                vibrate(25, 90)
            }
            GameEvent.SIX_ROLLED -> {
                playTone(ToneGenerator.TONE_PROP_ACK, 90)
                vibrate(55, 180)
            }
            GameEvent.TOKEN_MOVED -> {
                playTone(ToneGenerator.TONE_CDMA_PIP, 35)
                vibrate(18, 70)
            }
            GameEvent.CAPTURE_MADE -> {
                playTone(ToneGenerator.TONE_SUP_CONFIRM, 140)
                vibrate(90, 255)
            }
            GameEvent.REACHED_HOME, GameEvent.GAME_WON -> {
                playTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 180)
                vibrate(120, 255)
            }
            GameEvent.THREE_SIXES_PENALTY -> {
                playTone(ToneGenerator.TONE_PROP_NACK, 120)
                vibrate(70, 160)
            }
            GameEvent.NONE -> Unit
        }
    }

    private fun playTone(tone: Int, durationMs: Int) {
        if (soundEnabled) runCatching { toneGen?.startTone(tone, durationMs) }
    }

    private fun vibrate(ms: Long, amp: Int) {
        if (!hapticsEnabled) return
        vibrator?.vibrate(VibrationEffect.createOneShot(ms, amp))
    }

    fun release() {
        runCatching { toneGen?.release() }
    }
}

