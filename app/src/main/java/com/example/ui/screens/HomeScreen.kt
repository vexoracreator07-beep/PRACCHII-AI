package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Conversation
import com.example.data.model.DataUiState
import com.example.data.model.InteractionMode
import com.example.data.model.UserSettings
import com.example.ui.components.AiHonestyBadge
import com.example.ui.components.AuroraCard
import com.example.ui.components.CosmicBackground
import com.example.ui.components.OnlineStatusPill
import com.example.ui.components.PracchiiAvatar
import com.example.ui.state.AiReplyState
import com.example.ui.theme.AmethystViolet
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.OrchidPink
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.SoftBlush
import com.example.ui.theme.SoftLilacText

@Composable
fun HomeScreen(
    settings: UserSettings,
    conversationsState: DataUiState<List<Conversation>>,
    aiState: AiReplyState,
    onStartChat: () -> Unit,
    onStartChatWithPrompt: (String) -> Unit,
    onStartVoice: () -> Unit,
    onOpenConversation: (String) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPrivacy: () -> Unit
) {
    val quickPrompts = listOf(
        "आज का दिन अच्छा बनाने की टिप दो",
        "एक मज़ेदार हिंदी जोक सुनाओ",
        "पढ़ाई पर फोकस कैसे बढ़ाएं?",
        "आज के लिए एक छोटा टाइम-टेबल बनाओ"
    )

    CosmicBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OnlineStatusPill(
                        label = stringResource(R.string.status_online),
                        dotColor = OnlineEmerald
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenProfile,
                            modifier = Modifier.testTag("home_profile_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "कैरेक्टर प्रोफ़ाइल",
                                tint = FrostWhite
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("home_settings_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "सेटिंग्स",
                                tint = FrostWhite
                            )
                        }
                    }
                }
            }

            // Hero PRACCHII 3D companion stage
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PracchiiAvatar(
                        size = 248.dp,
                        mood = aiState.currentMood,
                        avatarMode = settings.parsedAvatarMode,
                        isThinking = aiState.isGenerating,
                        modifier = Modifier.clickable(onClick = onOpenProfile)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "नमस्ते, ${settings.greetingName}!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = FrostWhite
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.greeting_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftLilacText,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    AiHonestyBadge()
                }
            }

            // Primary Dual Action Cards: Start Chat & Start Voice
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(OrchidPink, Color(0xFF9333EA))
                                )
                            )
                            .clickable(onClick = onStartChat)
                            .padding(18.dp)
                            .testTag("home_start_chat_card")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ChatBubbleOutline,
                                    contentDescription = null,
                                    tint = FrostWhite
                                )
                            }
                            Text(
                                text = stringResource(R.string.btn_start_chat),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = FrostWhite
                            )
                            Text(
                                text = "हिंदी व हिंग्लिश में बात करें",
                                style = MaterialTheme.typography.labelMedium,
                                color = SoftBlush
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(AmethystViolet, Color(0xFF4C1D95))
                                )
                            )
                            .clickable(onClick = onStartVoice)
                            .padding(18.dp)
                            .testTag("home_start_voice_card")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    tint = FrostWhite
                                )
                            }
                            Text(
                                text = stringResource(R.string.btn_start_voice),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = FrostWhite
                            )
                            Text(
                                text = "बोलकर सवाल पूछें और सुनें",
                                style = MaterialTheme.typography.labelMedium,
                                color = SoftLilacText
                            )
                        }
                    }
                }
            }

            // Quick Hindi starter chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "तुरंत पूछें",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = FrostWhite
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(quickPrompts) { prompt ->
                            Surface(
                                onClick = { onStartChatWithPrompt(prompt) },
                                shape = RoundedCornerShape(18.dp),
                                color = Color(0xFF221039),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    AmethystViolet.copy(alpha = 0.4f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = RoseGlow,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = prompt,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = FrostWhite,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Recent conversations section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "हाल की बातचीत",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = FrostWhite
                    )
                    TextButton(
                        onClick = onOpenHistory,
                        modifier = Modifier.testTag("home_view_history_btn")
                    ) {
                        Text("सभी देखें", color = RoseGlow)
                    }
                }
            }

            when (conversationsState) {
                is DataUiState.Loading -> {
                    item {
                        AuroraCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "बातचीत लोड हो रही हैं…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SoftLilacText,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    }
                }

                is DataUiState.Error -> {
                    item {
                        AuroraCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = conversationsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = RoseGlow,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    }
                }

                is DataUiState.Success -> {
                    val recents = conversationsState.data.take(3)
                    if (recents.isEmpty()) {
                        item {
                            AuroraCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.History,
                                        contentDescription = null,
                                        tint = RoseGlow
                                    )
                                    Column {
                                        Text(
                                            text = "अभी कोई बातचीत सेव नहीं है",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = FrostWhite
                                        )
                                        Text(
                                            text = "ऊपर से चैट या वॉइस बातचीत शुरू करें।",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = SoftLilacText
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        items(recents, key = { it.id }) { conv ->
                            AuroraCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenConversation(conv.id) }
                                    .testTag("recent_conv_${conv.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (conv.parsedMode == InteractionMode.VOICE)
                                                    AmethystViolet.copy(alpha = 0.25f)
                                                else
                                                    OrchidPink.copy(alpha = 0.22f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (conv.parsedMode == InteractionMode.VOICE)
                                                Icons.Rounded.GraphicEq
                                            else
                                                Icons.Rounded.ChatBubbleOutline,
                                            contentDescription = null,
                                            tint = RoseGlow,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = conv.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = FrostWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = conv.lastMessagePreview.ifEmpty { conv.parsedMood.labelHi },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = SoftLilacText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = "${conv.messageCount} संदेश",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SoftLilacText
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Footer privacy shortcut
            item {
                AuroraCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenPrivacy)
                        .testTag("home_privacy_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PrivacyTip,
                            contentDescription = null,
                            tint = OnlineEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.privacy_notice_short),
                            style = MaterialTheme.typography.labelMedium,
                            color = SoftLilacText
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}
