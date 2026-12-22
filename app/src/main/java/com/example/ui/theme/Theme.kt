package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = TerracottaOnPrimary,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = TerracottaOnContainer,
    secondary = BeeswaxSecondary,
    onSecondary = BeeswaxOnSecondary,
    secondaryContainer = BeeswaxContainer,
    onSecondaryContainer = BeeswaxOnContainer,
    tertiary = SageTertiary,
    onTertiary = SageOnTertiary,
    tertiaryContainer = SageContainer,
    onTertiaryContainer = SageOnContainer,
    background = ParchmentBackground,
    onBackground = InkPrimary,
    surface = ParchmentBackground,
    onSurface = InkPrimary,
    surfaceVariant = ParchmentSurfaceHigh,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = ParchmentCard,
    surfaceContainerLow = ParchmentSurface,
    surfaceContainer = ParchmentSurface,
    surfaceContainerHigh = ParchmentSurfaceHigh,
    surfaceContainerHighest = ColorMixHelper.surfaceHighestLight,
    outline = OutlineWarm,
    outlineVariant = OutlineSubtle,
    error = ErrorClay,
    errorContainer = ErrorContainerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = TerracottaDarkPrimary,
    onPrimary = TerracottaDarkOnPrimary,
    primaryContainer = TerracottaDarkContainer,
    onPrimaryContainer = TerracottaDarkOnContainer,
    secondary = BeeswaxDarkSecondary,
    onSecondary = BeeswaxDarkOnSecondary,
    secondaryContainer = BeeswaxDarkContainer,
    onSecondaryContainer = BeeswaxDarkOnContainer,
    tertiary = SageDarkTertiary,
    onTertiary = SageDarkOnTertiary,
    tertiaryContainer = SageDarkContainer,
    onTertiaryContainer = SageDarkOnContainer,
    background = SlateWaxBackground,
    onBackground = IvoryInk,
    surface = SlateWaxBackground,
    onSurface = IvoryInk,
    surfaceVariant = SlateWaxSurfaceHigh,
    onSurfaceVariant = IvoryInkSecondary,
    surfaceContainerLowest = SlateWaxCard,
    surfaceContainerLow = SlateWaxSurface,
    surfaceContainer = SlateWaxSurface,
    surfaceContainerHigh = SlateWaxSurfaceHigh,
    surfaceContainerHighest = ColorMixHelper.surfaceHighestDark,
    outline = OutlineDark,
    outlineVariant = OutlineDarkSubtle
)

private object ColorMixHelper {
    val surfaceHighestLight = androidx.compose.ui.graphics.Color(0xFFE6DAC6)
    val surfaceHighestDark = androidx.compose.ui.graphics.Color(0xFF362F26)
}

val PugillaresShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

val LocalIsDarkTheme = staticCompositionLocalOf { false }

@Composable
fun PugillaresTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    CompositionLocalProvider(LocalIsDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PugillaresTypography,
            shapes = PugillaresShapes,
            content = content
        )
    }
}
