package com.example.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AvatarMode
import com.example.data.model.LanguageMode
import com.example.data.model.UserSettings
import com.example.ui.components.AuroraCard
import com.example.ui.components.CosmicBackground
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.theme.AmethystViolet
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.OrchidPink
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.SoftLilacText
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    userEmail: String?,
    onSave: (
        preferredName: String,
        voiceSpeed: Double,
        voicePitch: Double,
        autoSpeakEnabled: Boolean,
        languageMode: LanguageMode,
        avatarMode: AvatarMode
    ) -> Unit,
    onTestVoice: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    var preferredName by remember(settings.preferredName) { mutableStateOf(settings.preferredName) }
    var voiceSpeed by remember(settings.voiceSpeed) { mutableDoubleStateOf(settings.voiceSpeed) }
    var voicePitch by remember(settings.voicePitch) { mutableDoubleStateOf(settings.voicePitch) }
    var autoSpeak by remember(settings.autoSpeakEnabled) { mutableStateOf(settings.autoSpeakEnabled) }
    var languageMode by remember(settings.languageMode) { mutableStateOf(settings.parsedLanguageMode) }
    var avatarMode by remember(settings.avatarMode) { mutableStateOf(settings.parsedAvatarMode) }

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
                        modifier = Modifier.testTag("settings_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "वापस",
                            tint = FrostWhite
                        )
                    }
                    Text(
                        text = "सेटिंग्स",
                        style = MaterialTheme.typography.titleLarge,
                        color = FrostWhite
                    )
                }
            }

            // Personal greeting name
            item {
                AuroraCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "आपका पसंदीदा नाम",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = FrostWhite
                        )
                        OutlinedTextField(
                            value = preferredName,
                            onValueChange = { if (it.length <= 50) preferredName = it },
                            placeholder = { Text("प्राची आपको किस नाम से बुलाए?", color = SoftLilacText) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = OrchidPink,
                                unfocusedBorderColor = AmethystViolet.copy(alpha = 0.35f),
                                focusedTextColor = FrostWhite,
                                unfocusedTextColor = FrostWhite
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_name_input")
                        )
                        if (!userEmail.isNullOrBlank()) {
                            Text(
                                text = "खाता: $userEmail",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftLilacText
                            )
                        }
                    }
                }
            }

            // Language & Avatar Style
            item {
                AuroraCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "बातचीत की भाषा",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = FrostWhite
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LanguageMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = languageMode == mode,
                                    onClick = { languageMode = mode },
                                    label = { Text(mode.labelHi) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = OrchidPink,
                                        selectedLabelColor = FrostWhite,
                                        containerColor = Color(0xFF281344),
                                        labelColor = SoftLilacText
                                    )
                                )
                            }
                        }
                        Text(
                            text = languageMode.descriptionHi,
                            style = MaterialTheme.typography.labelMedium,
                            color = SoftLilacText
                        )

                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "अवतार स्टाइल",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = FrostWhite
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AvatarMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = avatarMode == mode,
                                    onClick = { avatarMode = mode },
                                    label = { Text(mode.labelHi) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AmethystViolet,
                                        selectedLabelColor = FrostWhite,
                                        containerColor = Color(0xFF281344),
                                        labelColor = SoftLilacText
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Voice settings
            item {
                AuroraCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "जवाब अपने-आप बोलें",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = FrostWhite
                                )
                                Text(
                                    text = "चैट में आने वाले AI जवाब स्वतः सुनाएं",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SoftLilacText
                                )
                            }
                            Switch(
                                checked = autoSpeak,
                                onCheckedChange = { autoSpeak = it },
                                colors = SwitchDefaults.colors(checkedTrackColor = OrchidPink),
                                modifier = Modifier.testTag("settings_autospeak_switch")
                            )
                        }

                        Text(
                            text = String.format(Locale.US, "आवाज़ की गति: %.2fx", voiceSpeed),
                            style = MaterialTheme.typography.bodyMedium,
                            color = FrostWhite
                        )
                        Slider(
                            value = voiceSpeed.toFloat(),
                            onValueChange = { voiceSpeed = it.toDouble() },
                            valueRange = 0.6f..1.6f,
                            colors = SliderDefaults.colors(
                                thumbColor = OrchidPink,
                                activeTrackColor = OrchidPink,
                                inactiveTrackColor = AmethystViolet.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier.testTag("settings_speed_slider")
                        )

                        Text(
                            text = String.format(Locale.US, "आवाज़ की पिच: %.2fx", voicePitch),
                            style = MaterialTheme.typography.bodyMedium,
                            color = FrostWhite
                        )
                        Slider(
                            value = voicePitch.toFloat(),
                            onValueChange = { voicePitch = it.toDouble() },
                            valueRange = 0.7f..1.35f,
                            colors = SliderDefaults.colors(
                                thumbColor = AmethystViolet,
                                activeTrackColor = AmethystViolet,
                                inactiveTrackColor = AmethystViolet.copy(alpha = 0.35f)
                            )
                        )

                        Button(
                            onClick = onTestVoice,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF331854)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.testTag("settings_test_voice_btn")
                        ) {
                            Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = RoseGlow)
                            Spacer(Modifier.padding(4.dp))
                            Text("आवाज़ का नमूना सुनें", color = FrostWhite)
                        }
                    }
                }
            }

            // Save button
            item {
                GradientPrimaryButton(
                    text = "सेटिंग्स सहेजें",
                    onClick = {
                        onSave(
                            preferredName,
                            voiceSpeed,
                            voicePitch,
                            autoSpeak,
                            languageMode,
                            avatarMode
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_save_btn")
                )
            }

            // Shortcuts
            item {
                AuroraCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        SettingsLinkRow(
                            icon = Icons.Rounded.Person,
                            title = "PRACCHII कैरेक्टर प्रोफ़ाइल",
                            onClick = onOpenProfile
                        )
                        SettingsLinkRow(
                            icon = Icons.Rounded.PrivacyTip,
                            title = "गोपनीयता नीति और हमारे बारे में",
                            onClick = onOpenPrivacy
                        )
                    }
                }
            }

            // Sign Out
            item {
                Button(
                    onClick = onSignOut,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ErrorRose.copy(alpha = 0.16f),
                        contentColor = ErrorRose
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("settings_sign_out_btn")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                    Spacer(Modifier.padding(4.dp))
                    Text("साइन आउट करें", fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SettingsLinkRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = RoseGlow)
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = FrostWhite,
            modifier = Modifier.weight(1f)
        )
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = SoftLilacText)
    }
}
