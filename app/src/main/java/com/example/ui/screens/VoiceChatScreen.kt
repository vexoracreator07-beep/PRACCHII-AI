package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.ChatMessage
import com.example.data.model.DataUiState
import com.example.data.model.MessageSender
import com.example.data.model.UserSettings
import com.example.ui.components.AuroraCard
import com.example.ui.components.CosmicBackground
import com.example.ui.components.MicPermissionRationaleDialog
import com.example.ui.components.OnlineStatusPill
import com.example.ui.components.PracchiiAvatar
import com.example.ui.state.AiReplyState
import com.example.ui.theme.AmethystViolet
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.OrchidPink
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.SoftBlush
import com.example.ui.theme.SoftLilacText
import com.example.voice.VoiceUiState
import java.util.Locale

@Composable
fun VoiceChatScreen(
    settings: UserSettings,
    messagesState: DataUiState<List<ChatMessage>>,
    aiState: AiReplyState,
    voiceState: VoiceUiState,
    onBack: () -> Unit,
    onStartVoiceTurn: () -> Unit,
    onStopVoice: () -> Unit,
    onToggleMute: () -> Unit,
    onCycleSpeed: () -> Unit
) {
    val context = LocalContext.current
    var showMicRationale by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onStartVoiceTurn()
    }

    val lastAiReply = (messagesState as? DataUiState.Success)
        ?.data
        ?.lastOrNull { it.parsedSender == MessageSender.AI }
        ?.text
        .orEmpty()

    val displayCaption = when {
        voiceState.isListening && voiceState.partialTranscript.isNotBlank() -> voiceState.partialTranscript
        aiState.streamingText.isNotBlank() -> aiState.streamingText
        voiceState.isSpeaking && lastAiReply.isNotBlank() -> lastAiReply
        aiState.errorMessage != null -> aiState.errorMessage
        voiceState.statusError != null -> voiceState.statusError
        lastAiReply.isNotBlank() -> lastAiReply
        else -> "माइक बटन दबाएं और हिंदी में बोलिए। मैं आपकी बात ध्यान से सुनूँगी और जवाब दूँगी।"
    }

    val statusLabel = when {
        voiceState.isListening -> stringResource(R.string.status_listening)
        voiceState.isSpeaking -> stringResource(R.string.status_speaking)
        aiState.isGenerating -> stringResource(R.string.status_thinking)
        else -> "बोलने के लिए तैयार"
    }

    val statusDotColor = when {
        voiceState.isListening -> OnlineEmerald
        voiceState.isSpeaking -> OrchidPink
        aiState.isGenerating -> AmethystViolet
        else -> RoseGlow
    }

    val pulse = rememberInfiniteTransition(label = "mic_pulse")
    val micScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = if (voiceState.isListening) 1.12f else 1f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "mic_scale"
    )

    if (showMicRationale) {
        MicPermissionRationaleDialog(
            onAllow = {
                showMicRationale = false
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            },
            onDismiss = { showMicRationale = false }
        )
    }

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        onStopVoice()
                        onBack()
                    },
                    modifier = Modifier.testTag("voice_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "वापस",
                        tint = FrostWhite
                    )
                }
                OnlineStatusPill(label = statusLabel, dotColor = statusDotColor)
                Surface(
                    onClick = onCycleSpeed,
                    shape = RoundedCornerShape(50),
                    color = AmethystViolet.copy(alpha = 0.22f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AmethystViolet.copy(alpha = 0.5f)),
                    modifier = Modifier.testTag("voice_speed_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = "आवाज़ की गति",
                            tint = SoftBlush,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = String.format(Locale.US, "%.1fx", settings.voiceSpeed),
                            style = MaterialTheme.typography.labelMedium,
                            color = FrostWhite
                        )
                    }
                }
            }

            Spacer(Modifier.weight(0.6f))

            // Large 3D PRACCHII Voice Stage
            PracchiiAvatar(
                size = 290.dp,
                mood = aiState.currentMood,
                avatarMode = settings.parsedAvatarMode,
                isSpeaking = voiceState.isSpeaking,
                isListening = voiceState.isListening,
                isThinking = aiState.isGenerating,
                micRmsLevel = voiceState.micRmsLevel
            )

            Spacer(Modifier.height(14.dp))
            Text(
                text = "PRACCHII AI • ${aiState.currentMood.labelHi}",
                style = MaterialTheme.typography.titleLarge,
                color = FrostWhite
            )
            Spacer(Modifier.height(14.dp))

            // Live caption / transcript card
            AuroraCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = displayCaption,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (aiState.errorMessage != null || voiceState.statusError != null) ErrorRose else FrostWhite,
                    textAlign = TextAlign.Center,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                )
            }

            Spacer(Modifier.weight(1f))

            // Bottom voice control cluster: Mute | Big Mic | Stop
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(
                                if (voiceState.isMuted) ErrorRose.copy(alpha = 0.25f)
                                else Color(0xFF281344)
                            )
                            .testTag("voice_mute_btn")
                    ) {
                        Icon(
                            imageVector = if (voiceState.isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                            contentDescription = if (voiceState.isMuted) "अनम्यूट करें" else "म्यूट करें",
                            tint = if (voiceState.isMuted) ErrorRose else FrostWhite
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (voiceState.isMuted) "म्यूट है" else "आवाज़ चालू",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftLilacText
                    )
                }

                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .scale(micScale)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                if (voiceState.isListening) listOf(OnlineEmerald, Color(0xFF059669))
                                else listOf(OrchidPink, AmethystViolet)
                            )
                        )
                        .clickable {
                            if (voiceState.isListening) {
                                onStopVoice()
                            } else {
                                val hasPerm = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasPerm) {
                                    onStartVoiceTurn()
                                } else {
                                    showMicRationale = true
                                }
                            }
                        }
                        .testTag("voice_primary_mic_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (voiceState.isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                        contentDescription = if (voiceState.isListening) "सुनना रोकें" else "हिंदी में बोलें",
                        tint = FrostWhite,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(
                        onClick = onStopVoice,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF281344))
                            .testTag("voice_stop_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Stop,
                            contentDescription = "रोकें",
                            tint = RoseGlow
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "रोकें",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftLilacText
                    )
                }
            }

            Text(
                text = "PRACCHII एक AI साथी है • माइक केवल आपके दबाने पर सुनता है",
                style = MaterialTheme.typography.labelSmall,
                color = SoftLilacText.copy(alpha = 0.78f),
                fontWeight = FontWeight.Normal,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
    }
}
