package com.brb.app.call

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

enum class CallState { RINGING, ACTIVE }

private val MobileBackground = Color(0xFF0E0E10)
private val WorkBackground = Color(0xFF13161C)
private val AcceptGreen = Color(0xFF2FB457)
private val DeclineRed = Color(0xFFE5484D)
private val ControlGrey = Color(0xFF2A2C31)
private val PrimaryText = Color(0xFFF5F5F7)
private val SecondaryText = Color(0xFF9A9AA0)

@Composable
fun CallScreen(
    profile: CallProfile,
    state: CallState,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    onEnd: () -> Unit,
    onToggleMute: (Boolean) -> Unit,
    onToggleSpeaker: (Boolean) -> Unit
) {
    val background = when (profile.style) {
        CallStyle.MOBILE -> MobileBackground
        CallStyle.WORK_VIDEO -> WorkBackground
    }

    Surface(color = background, modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(72.dp))

            CallerBlock(profile = profile, state = state)

            Spacer(Modifier.weight(1f))

            when (state) {
                CallState.RINGING -> RingingControls(onAccept = onAccept, onDecline = onDecline)
                CallState.ACTIVE -> ActiveControls(
                    onEnd = onEnd,
                    onToggleMute = onToggleMute,
                    onToggleSpeaker = onToggleSpeaker
                )
            }

            Spacer(Modifier.height(56.dp))
        }
    }
}

@Composable
private fun CallerBlock(profile: CallProfile, state: CallState) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Avatar(profile = profile, pulsing = state == CallState.RINGING)

        Spacer(Modifier.height(28.dp))

        Text(
            text = profile.displayName,
            color = PrimaryText,
            fontSize = 34.sp,
            fontWeight = FontWeight.Normal,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        when (state) {
            CallState.RINGING -> Text(
                text = when (profile.style) {
                    CallStyle.MOBILE -> profile.subLabel
                    CallStyle.WORK_VIDEO -> "Incoming video call  ·  ${profile.subLabel}"
                },
                color = SecondaryText,
                fontSize = 16.sp
            )

            CallState.ACTIVE -> CallTimer()
        }
    }
}

@Composable
private fun Avatar(profile: CallProfile, pulsing: Boolean) {
    val transition = rememberInfiniteTransition(label = "avatar")
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = if (pulsing) 1.05f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .size((132 * scale).dp)
            .clip(CircleShape)
            .background(ControlGrey),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = profile.initials,
            color = PrimaryText,
            fontSize = 44.sp,
            fontWeight = FontWeight.Light
        )
    }
}

@Composable
private fun CallTimer() {
    var seconds by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            seconds++
        }
    }
    Text(
        text = "%d:%02d".format(seconds / 60, seconds % 60),
        color = SecondaryText,
        fontSize = 16.sp
    )
}

@Composable
private fun RingingControls(onAccept: () -> Unit, onDecline: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        CircleButton(
            icon = Icons.Filled.CallEnd,
            background = DeclineRed,
            contentDescription = "Decline",
            size = 72,
            onClick = onDecline
        )
        CircleButton(
            icon = Icons.Filled.Call,
            background = AcceptGreen,
            contentDescription = "Accept",
            size = 72,
            onClick = onAccept
        )
    }
}

@Composable
private fun ActiveControls(
    onEnd: () -> Unit,
    onToggleMute: (Boolean) -> Unit,
    onToggleSpeaker: (Boolean) -> Unit
) {
    var muted by remember { mutableStateOf(false) }
    var speaker by remember { mutableStateOf(false) }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            CircleButton(
                icon = if (muted) Icons.Filled.MicOff else Icons.Filled.Mic,
                background = if (muted) PrimaryText.copy(alpha = 0.9f) else ControlGrey,
                iconTint = if (muted) MobileBackground else PrimaryText,
                contentDescription = "Mute",
                size = 60
            ) {
                muted = !muted
                onToggleMute(muted)
            }
            CircleButton(
                icon = Icons.Filled.VolumeUp,
                background = if (speaker) PrimaryText.copy(alpha = 0.9f) else ControlGrey,
                iconTint = if (speaker) MobileBackground else PrimaryText,
                contentDescription = "Speaker",
                size = 60
            ) {
                speaker = !speaker
                onToggleSpeaker(speaker)
            }
        }

        Spacer(Modifier.height(40.dp))

        CircleButton(
            icon = Icons.Filled.CallEnd,
            background = DeclineRed,
            contentDescription = "End call",
            size = 72,
            onClick = onEnd
        )
    }
}

@Composable
private fun CircleButton(
    icon: ImageVector,
    background: Color,
    contentDescription: String,
    size: Int,
    iconTint: Color = Color.White,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    // Real call screens have no ripple on the big round buttons.
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(background)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier
                .size((size * 0.42).dp)
                .alpha(0.95f)
        )
    }
}
