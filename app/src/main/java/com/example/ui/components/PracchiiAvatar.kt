package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AvatarMode
import com.example.data.model.CompanionMood
import com.example.ui.theme.AmethystViolet
import com.example.ui.theme.ElectricIris
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.OrchidPink
import com.example.ui.theme.RoseGlow
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun PracchiiAvatar(
    size: Dp,
    mood: CompanionMood = CompanionMood.FRIENDLY,
    avatarMode: AvatarMode = AvatarMode.STYLIZED_3D,
    isSpeaking: Boolean = false,
    isListening: Boolean = false,
    isThinking: Boolean = false,
    micRmsLevel: Float = 0f,
    modifier: Modifier = Modifier
) {
    val moodAccent = remember(mood) {
        when (mood) {
            CompanionMood.HAPPY -> OrchidPink
            CompanionMood.CARING -> RoseGlow
            CompanionMood.CURIOUS -> ElectricIris
            CompanionMood.PLAYFUL -> Color(0xFFF43F5E)
            CompanionMood.THINKING -> AmethystViolet
            CompanionMood.FRIENDLY -> ElectricIris
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "pracchii_avatar_motion")

    // Subtle organic breathing sway
    val breatheOffset by infiniteTransition.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )

    val haloRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isThinking) 5500 else 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "halo_rotation"
    )

    val pulseProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when {
                    isListening -> 1250
                    isSpeaking -> 900
                    else -> 2600
                },
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )

    // Natural blinking scheduler (every 3.0s - 5.2s)
    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(Random.nextLong(2900L, 5200L))
            isBlinking = true
            delay(145L)
            isBlinking = false
        }
    }

    // Smooth speaking mouth alternation synced to active speech
    var mouthOpenFrame by remember { mutableStateOf(false) }
    LaunchedEffect(isSpeaking) {
        if (!isSpeaking) {
            mouthOpenFrame = false
        } else {
            while (isSpeaking) {
                mouthOpenFrame = !mouthOpenFrame
                delay(Random.nextLong(130L, 240L))
            }
        }
    }

    val targetTilt = when {
        isListening -> 2.8f
        isThinking -> -2.2f
        mood == CompanionMood.PLAYFUL -> 2.0f
        else -> 0f
    }
    val headTilt by animateFloatAsState(
        targetValue = targetTilt,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 220f),
        label = "head_tilt"
    )

    val animatedRms by animateFloatAsState(
        targetValue = if (isListening) micRmsLevel.coerceIn(0f, 1f) else if (isSpeaking) 0.55f else 0f,
        animationSpec = tween(durationMillis = 120),
        label = "rms"
    )

    val speakAlpha by animateFloatAsState(
        targetValue = if (mouthOpenFrame && !isBlinking) 1f else 0f,
        animationSpec = tween(durationMillis = 90),
        label = "speak_alpha"
    )

    val blinkAlpha by animateFloatAsState(
        targetValue = if (isBlinking) 1f else 0f,
        animationSpec = tween(durationMillis = 65),
        label = "blink_alpha"
    )

    val auraColor = when {
        isListening -> OnlineEmerald
        isSpeaking -> OrchidPink
        isThinking -> AmethystViolet
        else -> moodAccent
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Outer luminous halo rings & stardust motes
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val baseRadius = this.size.minDimension * 0.42f

            // Ambient radial glow behind PRACCHII
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        auraColor.copy(alpha = 0.42f + animatedRms * 0.25f),
                        AmethystViolet.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = this.size.minDimension * 0.50f
                ),
                radius = this.size.minDimension * 0.50f,
                center = center
            )

            // Reactive pulse ring when listening / speaking / idle
            val ringExpand = (0.04f + pulseProgress * (0.10f + animatedRms * 0.08f))
            val ringRadius = baseRadius * (1f + ringExpand)
            drawCircle(
                color = auraColor.copy(alpha = (1f - pulseProgress) * (if (isListening || isSpeaking) 0.65f else 0.25f)),
                radius = ringRadius,
                center = center,
                style = Stroke(width = if (isListening || isSpeaking) 3.5.dp.toPx() else 1.5.dp.toPx())
            )

            // Rotating holographic arc
            val arcRadius = baseRadius * 1.035f
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(Color.Transparent, OrchidPink, ElectricIris, Color.Transparent),
                    center = center
                ),
                startAngle = haloRotation,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(center.x - arcRadius, center.y - arcRadius),
                size = Size(arcRadius * 2f, arcRadius * 2f),
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
            )

            // Floating cosmic dust particles
            for (i in 0 until 6) {
                val angle = Math.toRadians((haloRotation * 0.6 + i * 60.0))
                val r = baseRadius * (1.06f + (i % 2) * 0.08f)
                val px = center.x + (cos(angle) * r).toFloat()
                val py = center.y + (sin(angle) * r).toFloat()
                drawCircle(
                    color = if (i % 2 == 0) RoseGlow.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.55f),
                    radius = (if (i % 2 == 0) 2.8.dp else 1.8.dp).toPx(),
                    center = Offset(px, py)
                )
            }
        }

        // Character frame
        val portraitSize = size * 0.80f
        Box(
            modifier = Modifier
                .size(portraitSize)
                .graphicsLayer {
                    translationY = breatheOffset + (if (isSpeaking && mouthOpenFrame) -2.2f else 0f)
                    rotationZ = headTilt
                    val scale = 1f + animatedRms * 0.03f
                    scaleX = scale
                    scaleY = scale
                }
                .clip(CircleShape)
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            auraColor.copy(alpha = 0.9f),
                            AmethystViolet.copy(alpha = 0.65f),
                            OrchidPink.copy(alpha = 0.85f)
                        )
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (avatarMode == AvatarMode.STYLIZED_3D) {
                val inspection = LocalInspectionMode.current
                val idlePreview = if (inspection) painterResource(R.drawable.img_pracchii_idle) else null
                val blinkPreview = if (inspection) painterResource(R.drawable.img_pracchii_blink) else null
                val speakPreview = if (inspection) painterResource(R.drawable.img_pracchii_speaking) else null

                AsyncImage(
                    model = R.drawable.img_pracchii_idle,
                    contentDescription = "PRACCHII 3D AI Avatar",
                    placeholder = idlePreview,
                    error = idlePreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                AsyncImage(
                    model = R.drawable.img_pracchii_speaking,
                    contentDescription = null,
                    placeholder = speakPreview,
                    error = speakPreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(speakAlpha)
                )
                AsyncImage(
                    model = R.drawable.img_pracchii_blink,
                    contentDescription = null,
                    placeholder = blinkPreview,
                    error = blinkPreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(blinkAlpha)
                )
            } else {
                // Stylized animated vector fallback avatar (zero image dependency)
                CosmicVectorAvatar(
                    auraColor = auraColor,
                    isBlinking = isBlinking,
                    isSpeaking = mouthOpenFrame,
                    rmsLevel = animatedRms,
                    mood = mood
                )
            }
        }
    }
}

@Composable
private fun CosmicVectorAvatar(
    auraColor: Color,
    isBlinking: Boolean,
    isSpeaking: Boolean,
    rmsLevel: Float,
    mood: CompanionMood
) {
    Canvas(modifier = Modifier.fillMaxSize().padding(0.dp)) {
        // Background nebula
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF3B136B), ObsidianVoid),
                center = Offset(size.width * 0.5f, size.height * 0.4f),
                radius = size.maxDimension * 0.7f
            )
        )
        val cx = size.width / 2f
        val cy = size.height / 2f
        val w = size.width

        // Glowing eyes
        val eyeOffsetX = w * 0.17f
        val eyeY = cy - w * 0.06f
        val eyeRadiusX = w * 0.075f
        val eyeHeight = if (isBlinking) w * 0.014f else w * 0.095f

        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color.White, auraColor)),
            topLeft = Offset(cx - eyeOffsetX - eyeRadiusX, eyeY - eyeHeight / 2f),
            size = Size(eyeRadiusX * 2f, eyeHeight),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color.White, auraColor)),
            topLeft = Offset(cx + eyeOffsetX - eyeRadiusX, eyeY - eyeHeight / 2f),
            size = Size(eyeRadiusX * 2f, eyeHeight),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )

        // Expressive soundwave mouth
        val mouthY = cy + w * 0.16f
        val bars = 5
        val barSpacing = w * 0.065f
        val startX = cx - ((bars - 1) * barSpacing) / 2f
        for (i in 0 until bars) {
            val weight = 1f - kotlin.math.abs(i - 2) * 0.25f
            val baseH = when {
                isSpeaking -> w * (0.04f + 0.09f * weight + rmsLevel * 0.05f)
                mood == CompanionMood.HAPPY -> w * (0.032f + 0.025f * weight)
                else -> w * 0.022f
            }
            drawLine(
                color = RoseGlow,
                start = Offset(startX + i * barSpacing, mouthY - baseH / 2f),
                end = Offset(startX + i * barSpacing, mouthY + baseH / 2f),
                strokeWidth = w * 0.032f,
                cap = StrokeCap.Round
            )
        }
    }
}
