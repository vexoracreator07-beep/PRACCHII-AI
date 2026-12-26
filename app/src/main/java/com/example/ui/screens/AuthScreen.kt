package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CompanionMood
import com.example.ui.components.AiHonestyBadge
import com.example.ui.components.AuroraCard
import com.example.ui.components.CosmicBackground
import com.example.ui.components.GoogleSignInButton
import com.example.ui.components.PracchiiAvatar
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.SoftLilacText

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onOpenPrivacy: () -> Unit
) {
    var errorMessage by remember { mutableStateOf<String?>(null) }

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            PracchiiAvatar(
                size = 200.dp,
                mood = CompanionMood.FRIENDLY
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "PRACCHII AI",
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                color = FrostWhite
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "नमस्ते! शुरू करने के लिए अपने Google खाते से सुरक्षित साइन इन करें।",
                style = MaterialTheme.typography.bodyLarge,
                color = SoftLilacText,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(14.dp))
            AiHonestyBadge()
            Spacer(Modifier.height(26.dp))

            AuroraCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "लॉगिन और सुरक्षित खाता",
                        style = MaterialTheme.typography.titleLarge,
                        color = FrostWhite
                    )
                    SecurityPointRow(
                        icon = Icons.Rounded.VerifiedUser,
                        text = "आपकी चैट और वॉइस सेटिंग्स केवल आपके खाते में सेव रहती हैं।"
                    )
                    SecurityPointRow(
                        icon = Icons.Rounded.Lock,
                        text = "Google Sign-In द्वारा प्रमाणित — कोई पासवर्ड Firestore में सेव नहीं होता।"
                    )

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = ErrorRose,
                            textAlign = TextAlign.Center
                        )
                    }

                    GoogleSignInButton(
                        onAuthSuccess = {
                            errorMessage = null
                            onAuthSuccess()
                        },
                        onAuthError = { message ->
                            errorMessage = message
                        }
                    )

                    Text(
                        text = stringResource(R.string.sign_in_note),
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftLilacText.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            TextButton(
                onClick = onOpenPrivacy,
                modifier = Modifier.testTag("auth_privacy_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PrivacyTip,
                    contentDescription = null,
                    tint = RoseGlow,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.size(6.dp))
                Text("गोपनीयता नीति और सुरक्षा जानकारी", color = RoseGlow)
            }
        }
    }
}

@Composable
private fun SecurityPointRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = OnlineEmerald,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = SoftLilacText
        )
    }
}
