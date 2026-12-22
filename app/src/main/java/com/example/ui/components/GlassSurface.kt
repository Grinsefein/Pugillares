package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalGlassEnabled
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.LocalIsDarkTheme

/**
 * Palette-safe frosted glass surface for floating chrome (search pill, editor pills, FAB labels).
 *
 * Why this pairs cleanly with colorful note palettes:
 * - Note cards stay solid, matte paper surfaces.
 * - Only floating chrome uses glass, tinted strictly with the active palette's *neutral* surface
 *   at high opacity so pastel notes underneath dissolve softly without muddy mixes or low contrast.
 * - A delicate vertical specular rim highlight creates tactile depth across both Light & Dark modes.
 */
@Composable
fun GlassChromeSurface(
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    elevation: Dp = 2.dp,
    content: @Composable () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val glassEnabled = LocalGlassEnabled.current
    val tokens = LocalGlassTokens.current

    val fillColor = when {
        glassEnabled && isDark -> tokens.darkFill
        glassEnabled && !isDark -> tokens.lightFill
        isDark -> tokens.darkSolidFill
        else -> tokens.lightSolidFill
    }
    val rimTop = if (isDark) tokens.darkRimTop else tokens.lightRimTop
    val rimBottom = if (isDark) tokens.darkRimBottom else tokens.lightRimBottom

    val border = remember(glassEnabled, rimTop, rimBottom) {
        if (glassEnabled) {
            BorderStroke(
                width = 1.dp,
                brush = Brush.verticalGradient(listOf(rimTop, rimBottom))
            )
        } else {
            BorderStroke(
                width = 1.dp,
                color = rimBottom
            )
        }
    }

    Surface(
        modifier = modifier,
        shape = shape,
        color = fillColor,
        border = border,
        tonalElevation = 0.dp,
        shadowElevation = if (isDark) 0.dp else elevation,
        content = content
    )
}
