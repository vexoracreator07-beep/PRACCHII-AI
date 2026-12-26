package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.CompanionMood
import com.example.ui.components.AuroraCard
import com.example.ui.components.CosmicBackground
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.PracchiiAvatar
import com.example.ui.theme.AmethystViolet
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.OrchidPink
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.SoftLilacText
import kotlinx.coroutines.launch

private data class OnboardingPageData(
    val title: String,
    val subtitle: String,
    val badge: String,
    val icon: ImageVector,
    val mood: CompanionMood,
    val isSpeaking: Boolean = false,
    val isListening: Boolean = false
)

@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    val pages = listOf(
        OnboardingPageData(
            title = "मिलिए PRACCHII से",
            subtitle = "आपकी दोस्ताना, स्मार्ट और विनम्र 3D हिंदी AI साथी। पढ़ाई, सवाल और रोज़मर्रा के काम में तुरंत मदद।",
            badge = "प्राकृतिक हिंदी और हिंग्लिश",
            icon = Icons.Rounded.AutoAwesome,
            mood = CompanionMood.HAPPY
        ),
        OnboardingPageData(
            title = "आवाज़ में सीधी बातचीत",
            subtitle = "माइक दबाकर हिंदी में बोलिए और प्राची की मधुर हिंदी आवाज़ में तुरंत जवाब सुनिए। स्पीड भी अपने हिसाब से सेट करें।",
            badge = "लाइव वॉइस इंटरैक्शन",
            icon = Icons.Rounded.GraphicEq,
            mood = CompanionMood.CURIOUS,
            isListening = true
        ),
        OnboardingPageData(
            title = "सुरक्षित, ईमानदार और निजी",
            subtitle = "PRACCHII एक AI कैरेक्टर है, इंसान नहीं। आपका डेटा आपके Google खाते से सुरक्षित रहता है और माइक कभी छिपकर चालू नहीं होता।",
            badge = "Zero-Trust गोपनीयता",
            icon = Icons.Rounded.Security,
            mood = CompanionMood.CARING,
            isSpeaking = true
        )
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    CosmicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PRACCHII AI",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = FrostWhite
                )
                TextButton(
                    onClick = onComplete,
                    modifier = Modifier.testTag("onboarding_skip_btn")
                ) {
                    Text("छोड़ें", color = SoftLilacText)
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                val page = pages[pageIndex]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    PracchiiAvatar(
                        size = 240.dp,
                        mood = page.mood,
                        isSpeaking = page.isSpeaking,
                        isListening = page.isListening
                    )
                    Spacer(Modifier.height(28.dp))
                    AuroraCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = page.icon,
                                    contentDescription = null,
                                    tint = RoseGlow,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = page.badge,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RoseGlow
                                )
                            }
                            Text(
                                text = page.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = FrostWhite,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = page.subtitle,
                                style = MaterialTheme.typography.bodyLarge,
                                color = SoftLilacText,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Pager indicator dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 18.dp)
            ) {
                repeat(pages.size) { idx ->
                    val active = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(if (active) 28.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (active) OrchidPink else AmethystViolet.copy(alpha = 0.35f))
                    )
                }
            }

            val isLast = pagerState.currentPage == pages.lastIndex
            GradientPrimaryButton(
                text = if (isLast) "शुरू करें" else "आगे बढ़ें",
                onClick = {
                    if (isLast) {
                        onComplete()
                    } else {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_next_btn"),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = FrostWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
            Spacer(Modifier.height(10.dp))
        }
    }
}
