package com.brb.app.call

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.VibrationEffect
import android.os.VibratorManager
import android.util.Log

/**
 * Plays the incoming-call ringtone and vibration.
 *
 * Critical realism detail: if the phone is on silent or vibrate, a ringing call is an
 * immediate tell. We mirror what a real call does — vibrate only, no audio.
 */
class Ringer(private val context: Context) {

    private var player: MediaPlayer? = null
    private val audioManager = context.getSystemService(AudioManager::class.java)
    private val vibrator = context.getSystemService(VibratorManager::class.java)?.defaultVibrator

    /** Roughly matches a standard ring cadence: buzz, gap, buzz, longer gap. */
    private val ringPattern = longArrayOf(0, 1000, 1000, 1000, 2000)

    fun start(ringtoneUri: Uri?) {
        startVibration()

        // Silent / vibrate mode: no audio, exactly like a real incoming call.
        if (audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL) return

        val uri = ringtoneUri
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            ?: return

        try {
            player = MediaPlayer().apply {
                setDataSource(context, uri)
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                isLooping = true
                prepare()
                start()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Could not start ringtone", e)
            player = null
        }
    }

    private fun startVibration() {
        val v = vibrator ?: return
        if (audioManager.ringerMode == AudioManager.RINGER_MODE_SILENT) return
        v.vibrate(
            VibrationEffect.createWaveform(ringPattern, 1), // repeat from index 1
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                .build()
        )
    }

    fun stop() {
        vibrator?.cancel()
        player?.let {
            runCatching {
                if (it.isPlaying) it.stop()
                it.release()
            }
        }
        player = null
    }

    private companion object {
        const val TAG = "Ringer"
    }
}
