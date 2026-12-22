package com.example.ui.theme

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

/**
 * Cached Material 3 Expressive motion tokens tuned for crisp 60/120fps responsiveness:
 * - Zero per-recomposition SpringSpec allocations (cached val instances).
 * - Spatial specs use snappy springs with subtle bounce only where tactile.
 * - Effects specs use critically damped springs or tight tweens (zero overshoot).
 */
object PugillaresMotion {
    val fastSpatialFloat: SpringSpec<Float> = spring(
        dampingRatio = 0.82f,
        stiffness = 1100f
    )
    val emphasizedSpatialFloat: SpringSpec<Float> = spring(
        dampingRatio = 0.72f,
        stiffness = 920f
    )
    val defaultSpatialFloat: SpringSpec<Float> = spring(
        dampingRatio = 0.88f,
        stiffness = 680f
    )
    val fastSpatialDp: SpringSpec<Dp> = spring(
        dampingRatio = 0.84f,
        stiffness = 1100f
    )
    val defaultSpatialOffset: SpringSpec<IntOffset> = spring(
        dampingRatio = 0.9f,
        stiffness = 720f
    )
    val fastSpatialOffset: SpringSpec<IntOffset> = spring(
        dampingRatio = 0.9f,
        stiffness = 1150f
    )
    val fastSpatialIntSize: SpringSpec<IntSize> = spring(
        dampingRatio = 0.9f,
        stiffness = 1050f
    )
    val defaultSpatialRect: SpringSpec<Rect> = spring(
        dampingRatio = 0.9f,
        stiffness = 760f
    )

    val fastEffectsFloat: TweenSpec<Float> = tween(
        durationMillis = 150,
        easing = FastOutSlowInEasing
    )
    val defaultEffectsFloat: TweenSpec<Float> = tween(
        durationMillis = 200,
        easing = FastOutSlowInEasing
    )
    val slowEffectsFloat: TweenSpec<Float> = tween(
        durationMillis = 240,
        easing = FastOutSlowInEasing
    )
    val defaultEffectsSpec: SpringSpec<Color> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 900f
    )
    val fastEffectsColorSpec: SpringSpec<Color> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 1400f
    )

    // Backwards-compatible convenience wrappers returning cached instances
    fun fastSpatialFloat(): SpringSpec<Float> = fastSpatialFloat
    fun defaultSpatialFloat(): SpringSpec<Float> = defaultSpatialFloat
    fun fastSpatialDp(): SpringSpec<Dp> = fastSpatialDp
    fun defaultSpatialRect(): SpringSpec<Rect> = defaultSpatialRect
    fun defaultSpatialOffset(): SpringSpec<IntOffset> = defaultSpatialOffset
    fun fastSpatialOffset(): SpringSpec<IntOffset> = fastSpatialOffset
    fun fastSpatial(): SpringSpec<IntSize> = fastSpatialIntSize
    fun fastEffects(): TweenSpec<Float> = fastEffectsFloat
    fun defaultEffects(): TweenSpec<Float> = defaultEffectsFloat
    fun slowEffects(): TweenSpec<Float> = slowEffectsFloat
}
