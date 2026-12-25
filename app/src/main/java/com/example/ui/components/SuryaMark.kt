package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SolarAmber
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom glowing sun emblem used in the top header and AI message avatars.
 */
@Composable
fun SuryaSunIcon(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    animateGlow: Boolean = true,
    contentDesc: String? = null,
) {
    val transition = rememberInfiniteTransition(label = "surya_sun_glow")
    val rotation by if (animateGlow) {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 28_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "sun_rotation",
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    }

    val pulse by if (animateGlow) {
        transition.animateFloat(
            initialValue = 0.85f,
            targetValue = 1.15f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2_400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "sun_pulse",
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(1f) }
    }

    val semanticsModifier = if (contentDesc != null) {
        modifier.semantics { contentDescription = contentDesc }
    } else {
        modifier
    }

    Canvas(modifier = semanticsModifier.size(size)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val radius = this.size.minDimension / 2f

        // Soft outer radial aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    SaffronPrimary.copy(alpha = 0.42f * (pulse / 1.15f)),
                    SaffronGold.copy(alpha = 0.14f),
                    Color.Transparent,
                ),
                center = center,
                radius = radius * 1.15f * pulse,
            ),
            radius = radius * 1.15f,
            center = center,
        )

        // Subtle rotating sun rays
        rotate(degrees = rotation, pivot = center) {
            val rayCount = 12
            val innerR = radius * 0.56f
            val outerR = radius * 0.86f
            for (i in 0 until rayCount) {
                val angleRad = Math.toRadians(i * (360.0 / rayCount))
                val isMajor = i % 2 == 0
                val rayOuter = if (isMajor) outerR else radius * 0.75f
                val start = Offset(
                    x = center.x + (innerR * cos(angleRad)).toFloat(),
                    y = center.y + (innerR * sin(angleRad)).toFloat(),
                )
                val end = Offset(
                    x = center.x + (rayOuter * cos(angleRad)).toFloat(),
                    y = center.y + (rayOuter * sin(angleRad)).toFloat(),
                )
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(SolarAmber, SaffronPrimary),
                        start = start,
                        end = end,
                    ),
                    start = start,
                    end = end,
                    strokeWidth = (radius * if (isMajor) 0.11f else 0.08f).coerceAtLeast(1.8f),
                    cap = StrokeCap.Round,
                )
            }
        }

        // Core solar disc
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFF0B8),
                    SolarAmber,
                    SaffronPrimary,
                ),
                center = Offset(center.x - radius * 0.1f, center.y - radius * 0.1f),
                radius = radius * 0.52f,
            ),
            radius = radius * 0.41f,
            center = center,
        )
    }
}

/**
 * Clean golden 3-dot wave typing indicator shown before streaming tokens arrive.
 */
@Composable
fun SuryaTypingIndicator(
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "typing_dots")
    val dotOffsets = List(3) { index ->
        transition.animateFloat(
            initialValue = 0f,
            targetValue = -5f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 480,
                    delayMillis = index * 130,
                    easing = FastOutSlowInEasing,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "dot_$index",
        )
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            dotOffsets.forEachIndexed { idx, offsetState ->
                val alpha = 0.55f + (idx * 0.15f)
                Box(
                    modifier = Modifier
                        .offset(y = offsetState.value.dp)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(SolarAmber.copy(alpha = alpha), SaffronPrimary.copy(alpha = alpha)),
                            ),
                        ),
                )
            }
        }
        Text(
            text = stringResource(R.string.ai_thinking_label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * Animated vertical bars rendered inside the floating input bar while listening for voice.
 */
@Composable
fun VoiceWaveformBars(
    modifier: Modifier = Modifier,
    color: Color = SaffronPrimary,
) {
    val transition = rememberInfiniteTransition(label = "voice_wave")
    val heights = listOf(0.35f, 0.9f, 0.55f, 1f, 0.45f).mapIndexed { index, target ->
        transition.animateFloat(
            initialValue = 0.25f,
            targetValue = target,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 360 + index * 70,
                    easing = FastOutSlowInEasing,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "bar_$index",
        )
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        heights.forEach { state ->
            Box(
                modifier = Modifier
                    .size(width = 3.dp, height = (18f * state.value).dp.coerceAtLeast(4.dp))
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}
