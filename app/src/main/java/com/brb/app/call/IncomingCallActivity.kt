package com.brb.app.call

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

class IncomingCallActivity : ComponentActivity() {

    private lateinit var ringer: Ringer
    private lateinit var callAudio: CallAudio
    private lateinit var profile: CallProfile

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Show over the lock screen and wake the device, like a real incoming call.
        // Note we do NOT dismiss the keyguard here — a real call shows above it and
        // only unlocks once you answer.
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        enableEdgeToEdge()

        profile = DemoProfiles.byId(intent.getStringExtra(EXTRA_PROFILE_ID))
        ringer = Ringer(this)
        callAudio = CallAudio(this)

        // Back must not dismiss a ringing call.
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = Unit
        })

        ringer.start(profile.ringtoneUri)

        setContent {
            var state by remember { mutableStateOf(CallState.RINGING) }

            CallScreen(
                profile = profile,
                state = state,
                onAccept = {
                    ringer.stop()
                    dismissKeyguardIfNeeded()
                    callAudio.startInCall(profile.answerAudioRes)
                    state = CallState.ACTIVE
                },
                onDecline = { finishCall() },
                onEnd = { finishCall() },
                onToggleMute = { callAudio.setMuted(it) },
                onToggleSpeaker = { callAudio.setSpeakerphone(it) }
            )
        }
    }

    private fun dismissKeyguardIfNeeded() {
        val km = getSystemService(KeyguardManager::class.java) ?: return
        if (km.isKeyguardLocked) {
            km.requestDismissKeyguard(this, null)
        }
    }

    private fun finishCall() {
        ringer.stop()
        callAudio.stop()
        finish()
    }

    override fun onDestroy() {
        ringer.stop()
        callAudio.stop()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_PROFILE_ID = "extra_profile_id"

        fun intent(context: Context, profileId: String): Intent =
            Intent(context, IncomingCallActivity::class.java).apply {
                putExtra(EXTRA_PROFILE_ID, profileId)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            }
    }
}
