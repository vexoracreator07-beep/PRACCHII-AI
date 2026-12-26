package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.AiHonestyBadge
import com.example.ui.components.PracchiiAvatar
import com.example.ui.theme.AmethystViolet
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OrchidPink
import com.example.ui.theme.SoftLilacText
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val logoScale = remember { Animatable(0.76f) }
    val contentAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        logoScale.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = 200f))
        contentAlpha.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        delay(1250L)
        onFinished()
    }

    val inspection = LocalInspectionMode.current
    val bgPreview = if (inspection) painterResource(R.drawable.img_splash_bg) else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        AsyncImage(
            model = R.drawable.img_splash_bg,
            contentDescription = null,
            placeholder = bgPreview,
            error = bgPreview,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x66090410),
                            Color(0xB3090410),
                            Color(0xE6090410)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            PracchiiAvatar(
                size = 210.dp,
                isThinking = false,
                modifier = Modifier.scale(logoScale.value)
            )
            Spacer(Modifier.height(28.dp))
            Text(
                text = "PRACCHII AI",
                style = MaterialTheme.typography.displayLarge.copy(
                    letterSpacing = 2.5.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = FrostWhite,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(contentAlpha.value)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.brand_tagline),
                style = MaterialTheme.typography.titleMedium,
                color = SoftLilacText,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(contentAlpha.value)
            )
            Spacer(Modifier.height(18.dp))
            AiHonestyBadge(modifier = Modifier.alpha(contentAlpha.value))
            Spacer(Modifier.height(44.dp))
            LinearProgressIndicator(
                modifier = Modifier
                    .size(width = 128.dp, height = 4.dp)
                    .clip(RoundedCornerShape(50))
                    .alpha(contentAlpha.value),
                color = OrchidPink,
                trackColor = AmethystViolet.copy(alpha = 0.25f)
            )
        }
    }
}
