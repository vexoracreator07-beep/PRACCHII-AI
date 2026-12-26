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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Conversation
import com.example.data.model.DataUiState
import com.example.data.model.InteractionMode
import com.example.ui.components.AuroraCard
import com.example.ui.components.CosmicBackground
import com.example.ui.theme.AmethystViolet
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.OrchidPink
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.SoftLilacText

@Composable
fun ChatHistoryScreen(
    conversationsState: DataUiState<List<Conversation>>,
    onBack: () -> Unit,
    onOpenConversation: (String) -> Unit,
    onDeleteConversation: (String) -> Unit,
    onClearAll: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var showClearAllDialog by remember { mutableStateOf(false) }

    if (showClearAllDialog) {
        AlertDialog(
            onDismissRequest = { showClearAllDialog = false },
            containerColor = Color(0xFF1F0E35),
            titleContentColor = FrostWhite,
            textContentColor = SoftLilacText,
            title = { Text("सारा चैट इतिहास हटाएँ?") },
            text = { Text("आपकी सभी बातचीत स्थायी रूप से आपके खाते से हटा दी जाएंगी।") },
            confirmButton = {
                Button(
                    onClick = {
                        showClearAllDialog = false
                        onClearAll()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRose)
                ) {
                    Text("सभी हटाएँ", color = Color(0xFF120621))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearAllDialog = false }) {
                    Text("रद्द करें", color = SoftLilacText)
                }
            }
        )
    }

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("history_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "वापस",
                        tint = FrostWhite
                    )
                }
                Text(
                    text = "चैट इतिहास",
                    style = MaterialTheme.typography.titleLarge,
                    color = FrostWhite,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { showClearAllDialog = true },
                    modifier = Modifier.testTag("history_clear_all_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = "सारा इतिहास हटाएँ",
                        tint = RoseGlow
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("बातचीत खोजें…", color = SoftLilacText) },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = RoseGlow)
                },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OrchidPink,
                    unfocusedBorderColor = AmethystViolet.copy(alpha = 0.35f),
                    focusedContainerColor = Color(0xFF1E0D33),
                    unfocusedContainerColor = Color(0xFF190B2B),
                    focusedTextColor = FrostWhite,
                    unfocusedTextColor = FrostWhite
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 6.dp)
                    .testTag("history_search_input")
            )

            when (conversationsState) {
                is DataUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = OrchidPink)
                    }
                }

                is DataUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = conversationsState.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = ErrorRose
                        )
                    }
                }

                is DataUiState.Success -> {
                    val filtered = remember(conversationsState.data, searchQuery) {
                        if (searchQuery.isBlank()) conversationsState.data
                        else conversationsState.data.filter {
                            it.title.contains(searchQuery, ignoreCase = true) ||
                                it.lastMessagePreview.contains(searchQuery, ignoreCase = true)
                        }
                    }

                    if (filtered.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "कोई बातचीत नहीं मिली।",
                                style = MaterialTheme.typography.bodyLarge,
                                color = SoftLilacText
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filtered, key = { it.id }) { conv ->
                                AuroraCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenConversation(conv.id) }
                                        .testTag("history_item_${conv.id}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (conv.parsedMode == InteractionMode.VOICE)
                                                        AmethystViolet.copy(alpha = 0.28f)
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
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${conv.messageCount} संदेश • ${conv.parsedMood.labelHi}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = RoseGlow
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDeleteConversation(conv.id) },
                                            modifier = Modifier.testTag("history_delete_${conv.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "हटाएँ",
                                                tint = SoftLilacText
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
