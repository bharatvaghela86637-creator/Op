package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AlexEmotion
import com.example.model.AvatarState
import com.example.model.VisemeShape
import com.example.ui.theme.AlexLineInk
import com.example.ui.theme.AlexMouthInner
import com.example.ui.theme.AlexSkinBase
import com.example.ui.theme.AlexSkinShadow
import com.example.ui.theme.AlexTeeth
import com.example.ui.theme.AlexTongue
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmotionExplainingSky
import com.example.ui.theme.EmotionHappyMint
import com.example.ui.theme.EmotionSadIndigo
import com.example.ui.theme.EmotionSurprisedAmber
import com.example.ui.theme.HologramIndigo
import com.example.ui.theme.HologramViolet
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay

@Composable
fun AlexAvatarStage(
    avatarState: AvatarState,
    emotion: AlexEmotion,
    viseme: VisemeShape,
    audioRms: Float,
    reducedMotion: Boolean,
    particlesEnabled: Boolean,
    outerSize: Dp,
    modifier: Modifier = Modifier,
) {
    val portraitRes = when (emotion) {
        AlexEmotion.HAPPY -> R.drawable.img_alex_happy_1798478847507
        AlexEmotion.THINKING, AlexEmotion.SAD -> R.drawable.img_alex_thinking_1798478848393
        AlexEmotion.SURPRISED -> R.drawable.img_alex_surprised_1798478847017
        AlexEmotion.IDLE, AlexEmotion.LISTENING, AlexEmotion.EXPLAINING ->
            R.drawable.img_alex_idle_1798478832830
    }

    val accentColor = emotionAccentColor(avatarState, emotion)
    val smoothRms by animateFloatAsState(
        targetValue = audioRms.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
        label = "smooth_rms",
    )

    val infiniteTransition = rememberInfiniteTransition(label = "alex_hologram")
    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (avatarState) {
                    AvatarState.THINKING -> 4_500
                    AvatarState.LISTENING -> 8_000
                    AvatarState.SPEAKING -> 7_000
                    AvatarState.IDLE -> 16_000
                },
                easing = LinearEasing,
            ),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ring_rotation",
    )

    val breathPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3_600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breath_phase",
    )

    val particlePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "particle_phase",
    )

    // Randomized natural blinking loop (skipped visually on HAPPY curved smiling eyes).
    var blinkAmount by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(reducedMotion, emotion) {
        if (reducedMotion || emotion == AlexEmotion.HAPPY) {
            blinkAmount = 0f
            return@LaunchedEffect
        }
        val rng = Random(System.currentTimeMillis())
        while (true) {
            delay(rng.nextLong(2_600L, 4_800L))
            // Crisp natural eyelid close-and-open
            val closeSteps = listOf(0.35f, 0.78f, 1f, 0.82f, 0.38f, 0f)
            for (v in closeSteps) {
                blinkAmount = v
                delay(24L)
            }
        }
    }

    val particles = remember {
        val rng = Random(42)
        List(22) { idx ->
            OrbitParticle(
                angleOffset = (idx.toFloat() / 22f) * (2f * PI).toFloat() + rng.nextFloat() * 0.25f,
                radiusFactor = 0.415f + rng.nextFloat() * 0.085f,
                sizeDp = 2.0f + rng.nextFloat() * 2.8f,
                speedFactor = if (idx % 2 == 0) 1f else -0.7f,
                isCyan = idx % 3 != 0,
            )
        }
    }

    val headOffsetY = if (reducedMotion) 0f else (breathPhase - 0.5f) * 6f
    val headTiltDeg = if (reducedMotion) {
        0f
    } else {
        when (avatarState) {
            AvatarState.LISTENING -> (breathPhase - 0.5f) * 3.0f
            AvatarState.THINKING -> -1.4f + (breathPhase - 0.5f) * 1.0f
            AvatarState.SPEAKING -> (breathPhase - 0.5f) * 1.8f + (smoothRms - 0.2f) * 1.2f
            AvatarState.IDLE -> (breathPhase - 0.5f) * 0.9f
        }
    }
    val breathScale = if (reducedMotion) {
        1f
    } else {
        1f + breathPhase * 0.014f + smoothRms * 0.018f
    }

    val portraitSize = outerSize * 0.74f
    val description = stringResource(R.string.avatar_content_desc)

    Box(
        modifier = modifier
            .size(outerSize)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        // Outer Ambient Glow + Audio-Reactive Waveform + Holographic Ring + Orbit Particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = size.minDimension * 0.37f
            val waveBaseRadius = baseRadius * 1.06f

            // Deep cosmic ambient glow
            val glowAlpha = 0.20f + breathPhase * 0.08f + smoothRms * 0.24f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = glowAlpha),
                        HologramViolet.copy(alpha = glowAlpha * 0.45f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = size.minDimension * 0.5f,
                ),
                radius = size.minDimension * 0.5f,
                center = center,
            )

            // 64-bar audio-reactive circular waveform
            drawCircularWaveform(
                center = center,
                baseRadius = waveBaseRadius,
                barCount = 64,
                phase = if (reducedMotion) 0f else particlePhase,
                rms = smoothRms,
                avatarState = avatarState,
                primaryColor = accentColor,
                secondaryColor = HologramViolet,
            )

            // Outer rotating dashed / segmented tech ring
            rotate(degrees = if (reducedMotion) 0f else ringRotation, pivot = center) {
                val ringDiameter = baseRadius * 2.09f
                val topLeft = Offset(center.x - ringDiameter / 2f, center.y - ringDiameter / 2f)
                val arcSize = Size(ringDiameter, ringDiameter)
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.95f),
                            HologramIndigo.copy(alpha = 0.7f),
                            HologramViolet.copy(alpha = 0.9f),
                            Color.Transparent,
                            accentColor.copy(alpha = 0.95f),
                        ),
                        center = center,
                    ),
                    startAngle = 0f,
                    sweepAngle = 290f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            // Inner crisp rim border
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(
                        accentColor,
                        ElectricBlue,
                        HologramViolet,
                    ),
                ),
                radius = baseRadius * 1.008f,
                center = center,
                style = Stroke(width = 2.6.dp.toPx()),
            )

            // Floating energy particles
            if (particlesEnabled && !reducedMotion) {
                particles.forEach { p ->
                    val angle = p.angleOffset + particlePhase * p.speedFactor
                    val radialPulse = (sin(particlePhase * 2f + p.angleOffset) * 0.015f) + (smoothRms * 0.03f)
                    val dist = size.minDimension * (p.radiusFactor + radialPulse)
                    val px = center.x + cos(angle) * dist
                    val py = center.y + sin(angle) * dist
                    val pColor = if (p.isCyan) accentColor else HologramViolet
                    drawCircle(
                        color = pColor.copy(alpha = 0.65f),
                        radius = p.sizeDp.dp.toPx(),
                        center = Offset(px, py),
                    )
                    drawCircle(
                        color = pColor.copy(alpha = 0.20f),
                        radius = (p.sizeDp * 2.3f).dp.toPx(),
                        center = Offset(px, py),
                    )
                }
            }
        }

        // Circular ALEX Portrait Frame with Crossfade + Real-time Facial Overlay
        Box(
            modifier = Modifier
                .size(portraitSize)
                .offset(y = headOffsetY.dp)
                .graphicsLayer {
                    scaleX = breathScale
                    scaleY = breathScale
                    rotationZ = headTiltDeg
                }
                .clip(CircleShape)
                .background(CosmicVoid),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = portraitRes,
                transitionSpec = {
                    fadeIn(animationSpec = tween(260)) togetherWith fadeOut(animationSpec = tween(260))
                },
                label = "alex_portrait_crossfade",
            ) { targetRes ->
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(targetRes)
                } else {
                    null
                }
                AsyncImage(
                    model = targetRes,
                    contentDescription = null,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // Real-time animated eyes (blinks, listening glint), viseme mouth lip-sync, and emotion overlays
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawEmotionAtmosphere(
                    emotion = emotion,
                    avatarState = avatarState,
                    phase = if (reducedMotion) 0f else particlePhase,
                )

                // Eyelid blink overlay (skip when already warmly squinting in HAPPY)
                if (blinkAmount > 0.02f && emotion != AlexEmotion.HAPPY) {
                    drawEyelidBlink(
                        eyeCenter = Offset(size.width * 0.405f, size.height * 0.435f),
                        eyeWidth = size.width * 0.095f,
                        eyeHeight = size.height * 0.044f,
                        amount = blinkAmount,
                        isLeftEye = true,
                    )
                    drawEyelidBlink(
                        eyeCenter = Offset(size.width * 0.595f, size.height * 0.435f),
                        eyeWidth = size.width * 0.095f,
                        eyeHeight = size.height * 0.044f,
                        amount = blinkAmount,
                        isLeftEye = false,
                    )
                }

                // Attentive electric eye glint while listening
                if (avatarState == AvatarState.LISTENING && blinkAmount < 0.25f) {
                    val glintAlpha = 0.35f + (smoothRms * 0.45f)
                    drawCircle(
                        color = ElectricCyan.copy(alpha = glintAlpha),
                        radius = size.width * 0.015f,
                        center = Offset(size.width * 0.405f, size.height * 0.434f),
                    )
                    drawCircle(
                        color = ElectricCyan.copy(alpha = glintAlpha),
                        radius = size.width * 0.015f,
                        center = Offset(size.width * 0.595f, size.height * 0.434f),
                    )
                }

                // Lip-sync viseme mouth overlay during speech
                if (avatarState == AvatarState.SPEAKING) {
                    drawAnimatedVisemeMouth(
                        center = Offset(size.width * 0.50f, size.height * 0.594f),
                        viseme = viseme,
                        rms = smoothRms,
                    )
                } else if (emotion == AlexEmotion.SAD) {
                    drawSadMouthOverlay(
                        center = Offset(size.width * 0.50f, size.height * 0.594f),
                    )
                }

                // Subtle bottom holographic vignette blending collar into frame ring
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent,
                            CosmicVoid.copy(alpha = 0.45f),
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.5f),
                        radius = size.minDimension * 0.52f,
                    ),
                    radius = size.minDimension * 0.5f,
                )
            }
        }
    }
}

private fun DrawScope.drawCircularWaveform(
    center: Offset,
    baseRadius: Float,
    barCount: Int,
    phase: Float,
    rms: Float,
    avatarState: AvatarState,
    primaryColor: Color,
    secondaryColor: Color,
) {
    val maxBarLength = when (avatarState) {
        AvatarState.SPEAKING -> size.minDimension * 0.088f
        AvatarState.LISTENING -> size.minDimension * 0.075f
        AvatarState.THINKING -> size.minDimension * 0.042f
        AvatarState.IDLE -> size.minDimension * 0.024f
    }

    for (i in 0 until barCount) {
        val theta = (i.toFloat() / barCount) * (2f * PI).toFloat()
        val harmonic1 = sin(theta * 5f + phase * 3f).toFloat()
        val harmonic2 = cos(theta * 9f - phase * 2f).toFloat()
        val waveShape = ((harmonic1 * 0.6f + harmonic2 * 0.4f) + 1f) * 0.5f

        val energy = when (avatarState) {
            AvatarState.SPEAKING -> 0.18f + waveShape * (0.28f + rms * 0.85f)
            AvatarState.LISTENING -> 0.16f + waveShape * (0.22f + rms * 0.90f)
            AvatarState.THINKING -> 0.25f + waveShape * 0.55f
            AvatarState.IDLE -> 0.18f + waveShape * 0.28f
        }

        val barLen = maxBarLength * energy
        val startR = baseRadius
        val endR = baseRadius + barLen
        val cosT = cos(theta)
        val sinT = sin(theta)

        val color = if (i % 2 == 0) primaryColor else secondaryColor
        drawLine(
            color = color.copy(alpha = (0.32f + energy * 0.58f).coerceIn(0f, 0.95f)),
            start = Offset(center.x + cosT * startR, center.y + sinT * startR),
            end = Offset(center.x + cosT * endR, center.y + sinT * endR),
            strokeWidth = 2.6.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawEyelidBlink(
    eyeCenter: Offset,
    eyeWidth: Float,
    eyeHeight: Float,
    amount: Float,
    isLeftEye: Boolean,
) {
    val lidHeight = eyeHeight * (0.95f * amount)
    val left = eyeCenter.x - eyeWidth * 0.52f
    val top = eyeCenter.y - eyeHeight * 0.50f

    // Skin-matched upper eyelid sweep
    drawRoundRect(
        color = AlexSkinBase,
        topLeft = Offset(left, top),
        size = Size(eyeWidth * 1.04f, lidHeight + eyeHeight * 0.12f),
        cornerRadius = CornerRadius(eyeHeight * 0.45f, eyeHeight * 0.45f),
    )

    // Crisp anime upper eyelash curve moving downward during blink
    val lashY = top + lidHeight
    val slope = if (isLeftEye) 1.5f else -1.5f
    val path = Path().apply {
        moveTo(left + eyeWidth * 0.04f, lashY + slope)
        quadraticTo(
            eyeCenter.x,
            lashY + eyeHeight * 0.18f * amount,
            left + eyeWidth * 1.00f,
            lashY - slope,
        )
    }
    drawPath(
        path = path,
        color = AlexLineInk,
        style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawAnimatedVisemeMouth(
    center: Offset,
    viseme: VisemeShape,
    rms: Float,
) {
    // Soft feathered skin patch over static mouth lips so dynamic viseme reads cleanly
    val patchW = size.width * 0.145f
    val patchH = size.height * 0.068f
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                AlexSkinBase,
                AlexSkinBase.copy(alpha = 0.94f),
                AlexSkinBase.copy(alpha = 0f),
            ),
            center = center,
            radius = patchW * 0.58f,
        ),
        topLeft = Offset(center.x - patchW / 2f, center.y - patchH / 2f),
        size = Size(patchW, patchH),
    )

    val ampBoost = 0.85f + rms * 0.35f
    when (viseme) {
        VisemeShape.CLOSED -> {
            drawLine(
                color = AlexLineInk.copy(alpha = 0.88f),
                start = Offset(center.x - size.width * 0.044f, center.y),
                end = Offset(center.x + size.width * 0.044f, center.y),
                strokeWidth = 2.1.dp.toPx(),
                cap = StrokeCap.Round,
            )
            // Subtle lower lip shadow
            drawLine(
                color = AlexSkinShadow.copy(alpha = 0.65f),
                start = Offset(center.x - size.width * 0.022f, center.y + size.height * 0.013f),
                end = Offset(center.x + size.width * 0.022f, center.y + size.height * 0.013f),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }

        VisemeShape.NARROW -> {
            val w = size.width * 0.088f
            val h = size.height * 0.016f * ampBoost
            drawOval(
                color = AlexMouthInner,
                topLeft = Offset(center.x - w / 2f, center.y - h / 2f),
                size = Size(w, h),
            )
            drawOval(
                color = AlexLineInk,
                topLeft = Offset(center.x - w / 2f, center.y - h / 2f),
                size = Size(w, h),
                style = Stroke(width = 1.5.dp.toPx()),
            )
        }

        VisemeShape.MID -> {
            val w = size.width * 0.082f
            val h = size.height * 0.027f * ampBoost
            drawOval(
                color = AlexMouthInner,
                topLeft = Offset(center.x - w / 2f, center.y - h / 2f),
                size = Size(w, h),
            )
            // Upper teeth bar
            drawRoundRect(
                color = AlexTeeth,
                topLeft = Offset(center.x - w * 0.34f, center.y - h * 0.42f),
                size = Size(w * 0.68f, h * 0.28f),
                cornerRadius = CornerRadius(4f, 4f),
            )
            // Tongue hint
            drawOval(
                color = AlexTongue,
                topLeft = Offset(center.x - w * 0.26f, center.y + h * 0.08f),
                size = Size(w * 0.52f, h * 0.36f),
            )
            drawOval(
                color = AlexLineInk,
                topLeft = Offset(center.x - w / 2f, center.y - h / 2f),
                size = Size(w, h),
                style = Stroke(width = 1.6.dp.toPx()),
            )
        }

        VisemeShape.WIDE -> {
            val w = size.width * 0.095f
            val h = size.height * 0.042f * ampBoost
            drawOval(
                color = AlexMouthInner,
                topLeft = Offset(center.x - w / 2f, center.y - h / 2f),
                size = Size(w, h),
            )
            drawRoundRect(
                color = AlexTeeth,
                topLeft = Offset(center.x - w * 0.36f, center.y - h * 0.42f),
                size = Size(w * 0.72f, h * 0.24f),
                cornerRadius = CornerRadius(6f, 6f),
            )
            drawOval(
                color = AlexTongue,
                topLeft = Offset(center.x - w * 0.30f, center.y + h * 0.05f),
                size = Size(w * 0.60f, h * 0.38f),
            )
            drawOval(
                color = AlexLineInk,
                topLeft = Offset(center.x - w / 2f, center.y - h / 2f),
                size = Size(w, h),
                style = Stroke(width = 1.7.dp.toPx()),
            )
        }

        VisemeShape.ROUND -> {
            val w = size.width * 0.056f
            val h = size.height * 0.036f * ampBoost
            drawOval(
                color = AlexMouthInner,
                topLeft = Offset(center.x - w / 2f, center.y - h / 2f),
                size = Size(w, h),
            )
            drawOval(
                color = AlexTongue,
                topLeft = Offset(center.x - w * 0.28f, center.y + h * 0.08f),
                size = Size(w * 0.56f, h * 0.32f),
            )
            drawOval(
                color = AlexLineInk,
                topLeft = Offset(center.x - w / 2f, center.y - h / 2f),
                size = Size(w, h),
                style = Stroke(width = 1.7.dp.toPx()),
            )
        }
    }
}

private fun DrawScope.drawSadMouthOverlay(center: Offset) {
    val patchW = size.width * 0.13f
    val patchH = size.height * 0.052f
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                AlexSkinBase,
                AlexSkinBase.copy(alpha = 0.85f),
                AlexSkinBase.copy(alpha = 0f),
            ),
            center = center,
            radius = patchW * 0.55f,
        ),
        topLeft = Offset(center.x - patchW / 2f, center.y - patchH / 2f),
        size = Size(patchW, patchH),
    )

    val path = Path().apply {
        moveTo(center.x - size.width * 0.036f, center.y + size.height * 0.008f)
        quadraticTo(
            center.x,
            center.y - size.height * 0.012f,
            center.x + size.width * 0.036f,
            center.y + size.height * 0.008f,
        )
    }
    drawPath(
        path = path,
        color = AlexLineInk.copy(alpha = 0.82f),
        style = Stroke(width = 2.0.dp.toPx(), cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawEmotionAtmosphere(
    emotion: AlexEmotion,
    avatarState: AvatarState,
    phase: Float,
) {
    when {
        emotion == AlexEmotion.SAD -> {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        EmotionSadIndigo.copy(alpha = 0.24f),
                        Color.Transparent,
                        CosmicVoid.copy(alpha = 0.20f),
                    ),
                ),
            )
        }

        emotion == AlexEmotion.EXPLAINING -> {
            // Subtle floating holographic gesture arcs near collar sides
            val pulse = 0.45f + (sin(phase * 2f) * 0.25f)
            drawArc(
                color = EmotionExplainingSky.copy(alpha = pulse),
                startAngle = 155f,
                sweepAngle = 55f,
                useCenter = false,
                topLeft = Offset(size.width * 0.06f, size.height * 0.14f),
                size = Size(size.width * 0.88f, size.height * 0.72f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
            )
            drawArc(
                color = ElectricCyan.copy(alpha = pulse),
                startAngle = -25f,
                sweepAngle = 55f,
                useCenter = false,
                topLeft = Offset(size.width * 0.06f, size.height * 0.14f),
                size = Size(size.width * 0.88f, size.height * 0.72f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
            )
        }

        emotion == AlexEmotion.HAPPY -> {
            val shimmer = 0.22f + (sin(phase * 3f) * 0.12f)
            drawCircle(
                color = EmotionHappyMint.copy(alpha = shimmer),
                radius = size.width * 0.03f,
                center = Offset(size.width * 0.20f, size.height * 0.26f),
            )
            drawCircle(
                color = ElectricCyan.copy(alpha = shimmer),
                radius = size.width * 0.022f,
                center = Offset(size.width * 0.81f, size.height * 0.22f),
            )
        }

        avatarState == AvatarState.THINKING -> {
            val orbitX = size.width * (0.50f + cos(phase * 3f) * 0.26f)
            val orbitY = size.height * (0.14f + sin(phase * 3f) * 0.04f)
            drawCircle(
                color = HologramViolet.copy(alpha = 0.65f),
                radius = 4.dp.toPx(),
                center = Offset(orbitX, orbitY),
            )
        }
    }
}

fun emotionAccentColor(avatarState: AvatarState, emotion: AlexEmotion): Color = when {
    avatarState == AvatarState.LISTENING -> ElectricCyan
    avatarState == AvatarState.THINKING -> HologramViolet
    emotion == AlexEmotion.HAPPY -> EmotionHappyMint
    emotion == AlexEmotion.SURPRISED -> EmotionSurprisedAmber
    emotion == AlexEmotion.SAD -> EmotionSadIndigo
    emotion == AlexEmotion.EXPLAINING -> EmotionExplainingSky
    else -> ElectricCyan
}

private data class OrbitParticle(
    val angleOffset: Float,
    val radiusFactor: Float,
    val sizeDp: Float,
    val speedFactor: Float,
    val isCyan: Boolean,
)
