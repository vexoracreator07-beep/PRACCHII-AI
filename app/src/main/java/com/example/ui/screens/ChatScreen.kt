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
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.ChatMessage
import com.example.data.model.CompanionMood
import com.example.data.model.DataUiState
import com.example.data.model.InteractionMode
import com.example.data.model.MessageSender
import com.example.data.model.UserSettings
import com.example.ui.components.AuroraCard
import com.example.ui.components.CosmicBackground
import com.example.ui.components.MicPermissionRationaleDialog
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

@Composable
fun ChatScreen(
    settings: UserSettings,
    messagesState: DataUiState<List<ChatMessage>>,
    aiState: AiReplyState,
    voiceState: VoiceUiState,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onRetryFailed: () -> Unit,
    onClearChat: () -> Unit,
    onOpenVoiceScreen: () -> Unit,
    onSpeakMessage: (String) -> Unit,
    onStopVoice: () -> Unit,
    onStartDictation: ((String) -> Unit) -> Unit
) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    var showClearDialog by remember { mutableStateOf(false) }
    var showMicRationale by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onStartDictation { transcript ->
                inputText = transcript
            }
        }
    }

    val messages = (messagesState as? DataUiState.Success)?.data ?: emptyList()

    LaunchedEffect(messages.size, aiState.streamingText.length, aiState.isGenerating) {
        val target = messages.size + (if (aiState.isGenerating || aiState.streamingText.isNotEmpty()) 1 else 0)
        if (target > 0) {
            listState.animateScrollToItem(target - 1)
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = Color(0xFF1F0E35),
            titleContentColor = FrostWhite,
            textContentColor = SoftLilacText,
            title = { Text("चैट साफ़ करें?") },
            text = { Text("यह बातचीत आपके खाते से स्थायी रूप से हटा दी जाएगी।") },
            confirmButton = {
                Button(
                    onClick = {
                        showClearDialog = false
                        onClearChat()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRose)
                ) {
                    Text("हटाएँ", color = Color(0xFF120621))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("रद्द करें", color = SoftLilacText)
                }
            }
        )
    }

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
                .imePadding()
        ) {
            // Chat Top Bar with reacting mini PRACCHII avatar
            Surface(
                color = Color(0xCC160829),
                tonalElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("chat_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "वापस",
                            tint = FrostWhite
                        )
                    }
                    PracchiiAvatar(
                        size = 48.dp,
                        mood = aiState.currentMood,
                        avatarMode = settings.parsedAvatarMode,
                        isSpeaking = voiceState.isSpeaking,
                        isListening = voiceState.isListening,
                        isThinking = aiState.isGenerating
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PRACCHII AI",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = FrostWhite
                        )
                        val statusText = when {
                            voiceState.isListening -> stringResource(R.string.status_listening)
                            voiceState.isSpeaking -> stringResource(R.string.status_speaking)
                            aiState.isGenerating -> stringResource(R.string.status_thinking)
                            else -> "AI साथी • ${aiState.currentMood.labelHi}"
                        }
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (voiceState.isListening) OnlineEmerald else RoseGlow
                        )
                    }
                    IconButton(
                        onClick = onOpenVoiceScreen,
                        modifier = Modifier.testTag("chat_open_voice_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = "वॉइस बातचीत मोड",
                            tint = RoseGlow
                        )
                    }
                    IconButton(
                        onClick = { showClearDialog = true },
                        modifier = Modifier.testTag("chat_clear_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "चैट साफ़ करें",
                            tint = SoftLilacText
                        )
                    }
                }
            }

            // Messages list
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (messages.isEmpty() && !aiState.isGenerating && aiState.streamingText.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 48.dp, start = 16.dp, end = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PracchiiAvatar(
                                size = 136.dp,
                                mood = CompanionMood.FRIENDLY,
                                avatarMode = settings.parsedAvatarMode
                            )
                            Text(
                                text = "नमस्ते ${settings.greetingName}! मैं PRACCHII हूँ",
                                style = MaterialTheme.typography.titleLarge,
                                color = FrostWhite
                            )
                            Text(
                                text = "मैं एक AI वर्चुअल साथी हूँ। हिंदी या Hinglish में कोई भी सवाल पूछिए, पढ़ाई में मदद लीजिए या मज़ेदार बात कीजिए।",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SoftLilacText
                            )
                        }
                    }
                }

                items(messages, key = { it.id }) { msg ->
                    MessageBubble(
                        message = msg,
                        isSpeaking = voiceState.isSpeaking,
                        onSpeak = { onSpeakMessage(msg.text) },
                        onStopSpeak = onStopVoice
                    )
                }

                if (aiState.streamingText.isNotEmpty()) {
                    item(key = "streaming_reply") {
                        AiStreamingBubble(
                            text = aiState.streamingText,
                            mood = aiState.currentMood
                        )
                    }
                } else if (aiState.isGenerating) {
                    item(key = "typing_indicator") {
                        TypingIndicatorBubble()
                    }
                }

                if (aiState.errorMessage != null) {
                    item(key = "ai_error_banner") {
                        AuroraCard(
                            borderColor = ErrorRose.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = aiState.errorMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SoftBlush,
                                    modifier = Modifier.weight(1f)
                                )
                                if (aiState.failedPrompt != null) {
                                    TextButton(
                                        onClick = onRetryFailed,
                                        modifier = Modifier.testTag("chat_retry_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = null,
                                            tint = RoseGlow,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text("फिर कोशिश", color = RoseGlow)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Input bar
            Surface(
                color = Color(0xE6140724),
                tonalElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (voiceState.isListening) {
                                onStopVoice()
                            } else {
                                val hasPerm = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasPerm) {
                                    onStartDictation { transcript -> inputText = transcript }
                                } else {
                                    showMicRationale = true
                                }
                            }
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (voiceState.isListening) OnlineEmerald.copy(alpha = 0.25f)
                                else AmethystViolet.copy(alpha = 0.22f)
                            )
                            .testTag("chat_mic_btn")
                    ) {
                        Icon(
                            imageVector = if (voiceState.isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = "हिंदी वॉइस इनपुट",
                            tint = if (voiceState.isListening) OnlineEmerald else RoseGlow
                        )
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = if (voiceState.isListening) "बोलिए, मैं सुन रही हूँ…" else "हिंदी या Hinglish में लिखें…",
                                color = SoftLilacText.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        shape = RoundedCornerShape(24.dp),
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = OrchidPink,
                            unfocusedBorderColor = AmethystViolet.copy(alpha = 0.35f),
                            focusedContainerColor = Color(0xFF1F0E35),
                            unfocusedContainerColor = Color(0xFF1B0B2E),
                            focusedTextColor = FrostWhite,
                            unfocusedTextColor = FrostWhite,
                            cursorColor = OrchidPink
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input_field")
                    )

                    IconButton(
                        onClick = {
                            val toSend = inputText.trim()
                            if (toSend.isNotEmpty() && !aiState.isGenerating) {
                                onSendMessage(toSend)
                                inputText = ""
                            }
                        },
                        enabled = inputText.isNotBlank() && !aiState.isGenerating,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    if (inputText.isNotBlank() && !aiState.isGenerating)
                                        listOf(OrchidPink, AmethystViolet)
                                    else
                                        listOf(Color(0xFF392351), Color(0xFF28193A))
                                )
                            )
                            .testTag("chat_send_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "भेजें",
                            tint = FrostWhite
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(
    message: ChatMessage,
    isSpeaking: Boolean,
    onSpeak: () -> Unit,
    onStopSpeak: () -> Unit
) {
    val isUser = message.parsedSender == MessageSender.USER
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 310.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 20.dp,
                        bottomStart = if (isUser) 20.dp else 6.dp,
                        bottomEnd = if (isUser) 6.dp else 20.dp
                    )
                )
                .background(
                    if (isUser) {
                        Brush.linearGradient(listOf(OrchidPink, Color(0xFF9333EA)))
                    } else {
                        Brush.linearGradient(listOf(Color(0xFF261241), Color(0xFF1A0B2E)))
                    }
                )
                .border(
                    width = 1.dp,
                    color = if (isUser) Color.Transparent else AmethystViolet.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 20.dp,
                        bottomStart = if (isUser) 20.dp else 6.dp,
                        bottomEnd = if (isUser) 6.dp else 20.dp
                    )
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            if (!isUser) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "PRACCHII • ${message.parsedEmotion.labelHi}",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoseGlow
                    )
                }
                Spacer(Modifier.height(4.dp))
            }
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyLarge,
                color = FrostWhite
            )
            if (!isUser) {
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TextButton(
                        onClick = if (isSpeaking) onStopSpeak else onSpeak,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                            contentDescription = "हिंदी में सुनें",
                            tint = SoftBlush,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isSpeaking) "रोकें" else "सुनें",
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftBlush
                        )
                    }
                }
            } else if (message.parsedInputMode == InteractionMode.VOICE) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "वॉइस संदेश",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftBlush.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
private fun AiStreamingBubble(text: String, mood: CompanionMood) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Column(
            modifier = Modifier
                .widthIn(max = 310.dp)
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 6.dp))
                .background(Color(0xFF261241))
                .border(
                    1.dp,
                    OrchidPink.copy(alpha = 0.45f),
                    RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 6.dp)
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = "PRACCHII • ${mood.labelHi}",
                style = MaterialTheme.typography.labelSmall,
                color = RoseGlow
            )
            Spacer(Modifier.height(4.dp))
            Text(text = text, style = MaterialTheme.typography.bodyLarge, color = FrostWhite)
        }
    }
}

@Composable
private fun TypingIndicatorBubble() {
    val transition = rememberInfiniteTransition(label = "typing")
    val a1 by transition.animateFloat(0.25f, 1f, infiniteRepeatable(tween(600), RepeatMode.Reverse), label = "d1")
    val a2 by transition.animateFloat(0.25f, 1f, infiniteRepeatable(tween(600, delayMillis = 180), RepeatMode.Reverse), label = "d2")
    val a3 by transition.animateFloat(0.25f, 1f, infiniteRepeatable(tween(600, delayMillis = 360), RepeatMode.Reverse), label = "d3")

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF261241))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(a1, a2, a3).forEach { alpha ->
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .alpha(alpha)
                        .clip(CircleShape)
                        .background(RoseGlow)
                )
            }
            Spacer(Modifier.width(4.dp))
            Text(
                text = stringResource(R.string.status_thinking),
                style = MaterialTheme.typography.labelMedium,
                color = SoftLilacText
            )
        }
    }
}
