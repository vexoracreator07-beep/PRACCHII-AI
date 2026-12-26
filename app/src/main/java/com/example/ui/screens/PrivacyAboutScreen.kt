package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.AuroraCard
import com.example.ui.components.CosmicBackground
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.SoftLilacText

@Composable
fun PrivacyAboutScreen(onBack: () -> Unit) {
    CosmicBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("privacy_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "वापस",
                            tint = FrostWhite
                        )
                    }
                    Text(
                        text = "गोपनीयता और हमारे बारे में",
                        style = MaterialTheme.typography.titleLarge,
                        color = FrostWhite
                    )
                }
            }

            item {
                PolicyCard(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "AI पहचान की पारदर्शिता",
                    body = "PRACCHII एक वर्चुअल AI कैरेक्टर है — असली इंसान नहीं। इसे सीखने, सामान्य प्रश्नों, योजना बनाने और सकारात्मक संवाद के लिए बनाया गया है। यह मानवीय रिश्तों का विकल्प नहीं है और भावनात्मक निर्भरता नहीं बढ़ाती।"
                )
            }

            item {
                PolicyCard(
                    icon = Icons.Rounded.MicOff,
                    title = "माइक्रोफ़ोन गोपनीयता गारंटी",
                    body = "माइक्रोफ़ोन अनुमति केवल तभी मांगी जाती है जब आप स्वयं वॉइस बटन दबाते हैं। कोई भी ऑडियो छिपकर रिकॉर्ड या बैकग्राउंड में सेव नहीं किया जाता।"
                )
            }

            item {
                PolicyCard(
                    icon = Icons.Rounded.Lock,
                    title = "Firebase सुरक्षा और आपका डेटा",
                    body = "आपकी चैट और वॉइस सेटिंग्स Cloud Firestore के Zero-Trust सुरक्षा नियमों के तहत केवल आपके अपने Google खाते (UID) तक सीमित रहती हैं। हम कभी भी पासवर्ड या अनावश्यक संवेदनशील डेटा स्टोर नहीं करते।"
                )
            }

            item {
                PolicyCard(
                    icon = Icons.Rounded.Shield,
                    title = "सुरक्षित Gemini AI एकीकरण",
                    body = "PRACCHII AI में कोई भी Gemini API कुंजी APK के भीतर शामिल नहीं होती। सभी AI अनुरोध Firebase AI Logic और App Check सुरक्षा के माध्यम से भेजे जाते हैं।"
                )
            }

            item {
                PolicyCard(
                    icon = Icons.Rounded.DeleteForever,
                    title = "इतिहास पर पूरा नियंत्रण",
                    body = "आप चैट स्क्रीन से वर्तमान बातचीत साफ़ कर सकते हैं या 'चैट इतिहास' स्क्रीन से किसी भी एक बातचीत अथवा पूरे इतिहास को स्थायी रूप से हटा सकते हैं।"
                )
            }

            item {
                PolicyCard(
                    icon = Icons.Rounded.VerifiedUser,
                    title = "उम्र-उपयुक्त सुरक्षित संवाद",
                    body = "ऐप में कोई भी वयस्क या अश्लील सामग्री अनुमत नहीं है। सभी उत्तर सम्मानजनक, सुरक्षित और उपयोगी रखने के लिए सिस्टम निर्देश लागू किए गए हैं।"
                )
            }

            item {
                AuroraCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "PRACCHII AI • संस्करण 1.0",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = FrostWhite
                        )
                        Text(
                            text = "Kotlin, Jetpack Compose, Firebase Auth, Cloud Firestore, Firebase AI Logic और Hindi Speech/TTS के साथ निर्मित।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftLilacText
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun PolicyCard(
    icon: ImageVector,
    title: String,
    body: String
) {
    AuroraCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (icon == Icons.Rounded.VerifiedUser) OnlineEmerald else RoseGlow,
                modifier = Modifier.size(24.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = FrostWhite
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SoftLilacText
                )
            }
        }
    }
}
