package com.recipe.ai.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = Primary, onPrimary = OnPrimary, primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer, secondary = Secondary, onSecondary = OnSecondary,
    secondaryContainer = SecondaryContainer, onSecondaryContainer = OnSecondaryContainer,
    tertiary = Tertiary, onTertiary = OnTertiary, tertiaryContainer = TertiaryContainer,
    background = Surface, onBackground = OnSurface, surface = Surface, onSurface = OnSurface,
    surfaceVariant = SurfaceContainerHigh, onSurfaceVariant = OnSurfaceVariant,
    error = Error, onError = OnError, errorContainer = ErrorContainer,
    outline = Outline, outlineVariant = OutlineVariant,
    surfaceContainerLowest = SurfaceContainerLowest, surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer, surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest
)

@Composable
fun AiRecipeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColorScheme, typography = Typography, content = content)
}
