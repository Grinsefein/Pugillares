package com.example.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.model.NotePalettePreset

val PugillaresShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

val LocalIsDarkTheme = staticCompositionLocalOf { false }
val LocalPalettePreset = staticCompositionLocalOf { NotePalettePreset.CLASSIC }
val LocalGlassEnabled = staticCompositionLocalOf { true }
val LocalGlassTokens = staticCompositionLocalOf { NotePalettePreset.CLASSIC.themeDefinition().glass }

@Composable
fun PugillaresTheme(
    palettePreset: NotePalettePreset = NotePalettePreset.CLASSIC,
    glassEnabled: Boolean = true,
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val definition = palettePreset.themeDefinition()
    val rawScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> definition.darkScheme
        else -> definition.lightScheme
    }

    // Smooth non-overshooting transitions on key structural colors when switching presets
    val bg = animateColorAsState(rawScheme.background, PugillaresMotion.defaultEffectsSpec, label = "theme_bg").value
    val primary = animateColorAsState(rawScheme.primary, PugillaresMotion.defaultEffectsSpec, label = "theme_primary").value
    val primaryContainer = animateColorAsState(rawScheme.primaryContainer, PugillaresMotion.defaultEffectsSpec, label = "theme_primary_c").value

    val animatedScheme: ColorScheme = rawScheme.copy(
        background = bg,
        surface = bg,
        primary = primary,
        primaryContainer = primaryContainer
    )

    CompositionLocalProvider(
        LocalIsDarkTheme provides darkTheme,
        LocalPalettePreset provides palettePreset,
        LocalGlassEnabled provides glassEnabled,
        LocalGlassTokens provides definition.glass
    ) {
        MaterialTheme(
            colorScheme = animatedScheme,
            typography = PugillaresTypography,
            shapes = PugillaresShapes,
            content = content
        )
    }
}
