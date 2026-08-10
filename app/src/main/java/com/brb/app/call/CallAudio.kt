package com.brb.app.call

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.PowerManager
import android.util.Log

/**
 * Handles everything that happens once the user "answers".
 *
 * Two things do most of the work here:
 *  1. Routing audio to the earpiece, so a bystander hears nothing and it sounds like a call.
 *  2. The proximity wake lock, so the screen dies when the phone is lifted to the ear —
 *     its absence is one of the most noticeable tells in a fake call app.
 */
class CallAudio(private val context: Context) {

    private val audioManager = context.getSystemService(AudioManager::class.java)
    private val powerManager = context.getSystemService(PowerManager::class.java)

    private var player: MediaPlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var previousMode = AudioManager.MODE_NORMAL

    fun startInCall(answerAudioRes: Int?) {
        previousMode = audioManager.mode
        audioManager.mode = AudioManager.MODE_IN_COMMUNICATION
        routeToEarpiece()
        acquireProximityLock()

        if (answerAudioRes == null) return

        try {
            player = MediaPlayer.create(
                context,
                answerAudioRes,
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
                audioManager.generateAudioSessionId()
            )?.apply {
                isLooping = true
                start()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Could not start answer audio", e)
        }
    }

    /**
     * setCommunicationDevice replaces the deprecated isSpeakerphoneOn on API 31+.
     * Falls back silently if no earpiece exists (tablets).
     */
    private fun routeToEarpiece() {
        val earpiece = audioManager.availableCommunicationDevices
            .firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE }
        if (earpiece != null) {
            audioManager.setCommunicationDevice(earpiece)
        }
    }

    fun setSpeakerphone(enabled: Boolean) {
        val wanted = if (enabled) {
            AudioDeviceInfo.TYPE_BUILTIN_SPEAKER
        } else {
            AudioDeviceInfo.TYPE_BUILTIN_EARPIECE
        }
        audioManager.availableCommunicationDevices
            .firstOrNull { it.type == wanted }
            ?.let { audioManager.setCommunicationDevice(it) }
    }

    fun setMuted(muted: Boolean) {
        // No mic is actually open, so this only needs to affect the far-end audio
        // to stay believable when the user taps mute.
        player?.setVolume(if (muted) 0f else 1f, if (muted) 0f else 1f)
    }

    @SuppressLint("WakelockTimeout")
    private fun acquireProximityLock() {
        val pm = powerManager ?: return
        if (!pm.isWakeLockLevelSupported(PowerManager.PROXIMITY_SCREEN_OFF_WAKE_LOCK)) return
        wakeLock = pm.newWakeLock(
            PowerManager.PROXIMITY_SCREEN_OFF_WAKE_LOCK,
            "brb:proximity"
        ).also { it.acquire() }
    }

    fun stop() {
        player?.let {
            runCatching {
                if (it.isPlaying) it.stop()
                it.release()
            }
        }
        player = null

        runCatching { audioManager.clearCommunicationDevice() }
        audioManager.mode = previousMode

        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
    }

    private companion object {
        const val TAG = "CallAudio"
    }
}
