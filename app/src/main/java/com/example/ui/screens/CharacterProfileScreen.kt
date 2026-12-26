package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.AvatarMode
import com.example.data.model.CompanionMood
import com.example.data.model.UserSettings
import com.example.ui.components.AiHonestyBadge
import com.example.ui.components.AuroraCard
import com.example.ui.components.CosmicBackground
import com.example.ui.components.PracchiiAvatar
import com.example.ui.theme.AmethystViolet
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.OrchidPink
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.SoftBlush
import com.example.ui.theme.SoftLilacText

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CharacterProfileScreen(
    settings: UserSettings,
    previewMood: CompanionMood,
    isSpeakingPreview: Boolean,
    onSelectMood: (CompanionMood) -> Unit,
    onToggleAvatarMode: (AvatarMode) -> Unit,
    onTestVoice: () -> Unit,
    onBack: () -> Unit
) {
    CosmicBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("profile_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "वापस",
                            tint = FrostWhite
                        )
                    }
                    Text(
                        text = "PRACCHII कैरेक्टर प्रोफ़ाइल",
                        style = MaterialTheme.typography.titleLarge,
                        color = FrostWhite
                    )
                }
            }

            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PracchiiAvatar(
                        size = 240.dp,
                        mood = previewMood,
                        avatarMode = settings.parsedAvatarMode,
                        isSpeaking = isSpeakingPreview,
                        isListening = previewMood == CompanionMood.CURIOUS
                    )
                    Text(
                        text = "PRACCHII",
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                        color = FrostWhite
                    )
                    Text(
                        text = previewMood.taglineHi,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftBlush,
                        textAlign = TextAlign.Center
                    )
                    AiHonestyBadge()
                }
            }

            // Live mood expression previewer
            item {
                AuroraCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "भाव (Expression) प्रीव्यू देखें",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = FrostWhite
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CompanionMood.entries.forEach { mood ->
                                FilterChip(
                                    selected = mood == previewMood,
                                    onClick = { onSelectMood(mood) },
                                    label = { Text(mood.labelHi) },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = OrchidPink,
                                        selectedLabelColor = FrostWhite,
                                        containerColor = Color(0xFF281344),
                                        labelColor = SoftLilacText
                                    ),
                                    modifier = Modifier.testTag("mood_chip_${mood.name}")
                                )
                            }
                        }
                    }
                }
            }

            // Avatar Style toggle (3D Portrait vs Animated Vector Fallback)
            item {
                AuroraCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "अवतार स्टाइल चुनें",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = FrostWhite
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AvatarMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = settings.parsedAvatarMode == mode,
                                    onClick = { onToggleAvatarMode(mode) },
                                    label = { Text(mode.labelHi) },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AmethystViolet,
                                        selectedLabelColor = FrostWhite,
                                        containerColor = Color(0xFF281344),
                                        labelColor = SoftLilacText
                                    ),
                                    modifier = Modifier.testTag("avatar_mode_${mode.name}")
                                )
                            }
                        }
                    }
                }
            }

            // Personality traits
            item {
                AuroraCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "PRACCHII का स्वभाव",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = FrostWhite
                        )
                        TraitRow(
                            icon = Icons.Rounded.SentimentSatisfiedAlt,
                            title = "दोस्ताना और हल्की मज़ाकिया",
                            desc = "सकारात्मक ऊर्जा और सम्मानजनक हास्य के साथ बात करती है।"
                        )
                        TraitRow(
                            icon = Icons.Rounded.School,
                            title = "पढ़ाई और काम में मददगार",
                            desc = "सवाल, नोट्स, योजना और रोज़मर्रा के कार्यों को सरल बनाती है।"
                        )
                        TraitRow(
                            icon = Icons.Rounded.FavoriteBorder,
                            title = "संवेदनशील लेकिन ईमानदार AI",
                            desc = "खुद को हमेशा एक AI कैरेक्टर बताती है और स्वस्थ सीमाएं रखती है।"
                        )
                        TraitRow(
                            icon = Icons.Rounded.RecordVoiceOver,
                            title = "प्राकृतिक हिंदी आवाज़",
                            desc = "आवाज़ सुनने के लिए नीचे प्रोफ़ाइल सैंपल चलाएं।"
                        )
                        FilterChip(
                            selected = true,
                            onClick = onTestVoice,
                            label = { Text("प्राची की आवाज़ सुनें") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = OrchidPink,
                                selectedLabelColor = FrostWhite,
                                selectedLeadingIconColor = FrostWhite
                            ),
                            modifier = Modifier.testTag("profile_test_voice_btn")
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun TraitRow(
    icon: ImageVector,
    title: String,
    desc: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = RoseGlow,
            modifier = Modifier.size(22.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = FrostWhite
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodyMedium,
                color = SoftLilacText
            )
        }
    }
}
