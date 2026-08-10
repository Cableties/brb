package com.brb.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.brb.app.call.DemoProfiles
import com.brb.app.call.IncomingCallActivity

/**
 * Step 1 harness. This is throwaway UI whose only job is to fire the call screen
 * so we can judge whether the illusion holds. The real launcher UI (presets,
 * profile editor) arrives in step 2.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    DevHarness()
                }
            }
        }
    }
}

@Composable
private fun DevHarness() {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("BRB — dev harness", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Tap a profile to fire the call screen immediately.",
            style = MaterialTheme.typography.bodyMedium
        )

        DemoProfiles.all.forEach { profile ->
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    context.startActivity(IncomingCallActivity.intent(context, profile.id))
                }
            ) {
                Text("${profile.displayName} — ${profile.style.name.lowercase()}")
            }
        }
    }
}
