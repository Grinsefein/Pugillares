package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.PugillaresMotion
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Material 3 Expressive morphing polygon LoadingIndicator drawn directly on GPU Canvas.
 * Smoothly morphs between organic rounded silhouettes (4-lobe soft square → 6-lobe flower → 8-lobe cookie)
 * while gently rotating — zero allocations per frame.
 */
@Composable
fun ExpressiveLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    indicatorColor: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color = Color.Transparent
) {
    val transition = rememberInfiniteTransition(label = "m3e_loading_indicator")
    val morphPhase = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "morph_phase"
    )
    val rotation = transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "morph_rot"
    )
    val path = remember { Path() }

    val wrapperModifier = if (containerColor != Color.Transparent) {
        modifier
            .size(size)
            .clip(CircleShape)
            .background(containerColor)
    } else {
        modifier.size(size)
    }

    Box(modifier = wrapperModifier, contentAlignment = Alignment.Center) {
        Canvas(
            modifier = Modifier.size(if (containerColor != Color.Transparent) size * 0.72f else size)
        ) {
            val cx = this.size.width * 0.5f
            val cy = this.size.height * 0.5f
            val baseRadius = minOf(cx, cy) * 0.8f
            val p = morphPhase.value
            val rot = rotation.value

            // Blend smoothly between 4-lobe rounded square, 6-lobe bloom, and 8-lobe cookie
            val amp4 = (1f - p) * 0.14f
            val amp6 = sin(p * PI.toFloat()) * 0.15f
            val amp8 = p * 0.13f

            val steps = 64
            val stepAngle = (2.0 * PI / steps).toFloat()
            path.rewind()
            for (i in 0..steps) {
                val theta = i * stepAngle
                val modulation = 1f +
                    amp4 * cos(4f * theta) +
                    amp6 * cos(6f * theta) +
                    amp8 * cos(8f * theta)
                val r = baseRadius * modulation
                val x = cx + cos(theta) * r
                val y = cy + sin(theta) * r
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()

            rotate(degrees = rot, pivot = Offset(cx, cy)) {
                drawPath(path = path, color = indicatorColor)
            }
        }
    }
}

/**
 * Compact Material 3 Expressive wavy circular progress indicator for buttons and status badges.
 * Uses GPU Canvas with reused Path & Stroke (zero per-frame allocations).
 */
@Composable
fun ExpressiveWavyCircularIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    strokeWidth: Dp = 2.2.dp,
    trackColor: Color = color.copy(alpha = 0.2f)
) {
    val transition = rememberInfiniteTransition(label = "m3e_wavy_circle")
    val spin = transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavy_spin"
    )
    val wavePhase = transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavy_arc_phase"
    )
    val sweep = transition.animateFloat(
        initialValue = 110f,
        targetValue = 250f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wavy_sweep"
    )
    val density = LocalDensity.current
    val stroke = remember(density, strokeWidth) {
        Stroke(width = with(density) { strokeWidth.toPx() }, cap = StrokeCap.Round)
    }
    val trackStroke = remember(density, strokeWidth) {
        Stroke(width = with(density) { (strokeWidth * 0.85f).toPx() }, cap = StrokeCap.Round)
    }
    val path = remember { Path() }

    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width * 0.5f
        val cy = this.size.height * 0.5f
        val radius = minOf(cx, cy) - stroke.width * 1.15f
        val waveAmp = stroke.width * 0.42f

        // Calm neutral track circle
        drawCircle(
            color = trackColor,
            radius = radius,
            center = Offset(cx, cy),
            style = trackStroke
        )

        val currentSweepRad = Math.toRadians(sweep.value.toDouble()).toFloat()
        val phase = wavePhase.value
        val segments = 36
        path.rewind()
        for (i in 0..segments) {
            val t = i.toFloat() / segments
            val angle = t * currentSweepRad
            val r = radius + sin(t * 24f - phase) * waveAmp
            val x = cx + cos(angle) * r
            val y = cy + sin(angle) * r
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        rotate(degrees = spin.value, pivot = Offset(cx, cy)) {
            drawPath(path = path, color = color, style = stroke)
        }
    }
}

/**
 * Tactile M3 Expressive press spring applied strictly inside graphicsLayer
 * so pressing buttons, cards, or swatches never triggers recomposition.
 */
fun Modifier.expressivePressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.94f
): Modifier = composed {
    val isPressed = interactionSource.collectIsPressedAsState()
    val scale = animateFloatAsState(
        targetValue = if (isPressed.value) pressedScale else 1f,
        animationSpec = PugillaresMotion.emphasizedSpatialFloat,
        label = "m3e_press_scale"
    )
    graphicsLayer {
        val s = scale.value
        scaleX = s
        scaleY = s
    }
}
