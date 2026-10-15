package com.example.kirvana.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val KColorScheme = lightColorScheme(
    primary = KColors.Primary,
    onPrimary = KColors.Surface,
    primaryContainer = KColors.PrimaryContainer,
    onPrimaryContainer = KColors.Ink,
    inversePrimary = KColors.PrimaryContainer,
    secondary = KColors.Ink,
    onSecondary = KColors.Surface,
    secondaryContainer = KColors.PrimaryContainer,
    onSecondaryContainer = KColors.Ink,
    tertiary = KColors.Accent,
    onTertiary = KColors.Surface,
    tertiaryContainer = KColors.AccentContainer,
    onTertiaryContainer = KColors.Ink,
    background = KColors.ScreenBackground,
    onBackground = KColors.Ink,
    surface = KColors.Surface,
    onSurface = KColors.Ink,
    surfaceVariant = KColors.ScreenBackground,
    onSurfaceVariant = KColors.OnSurfaceVariant,
    surfaceTint = KColors.Surface,
    inverseSurface = KColors.Ink,
    inverseOnSurface = KColors.Surface,
    error = KColors.Error,
    onError = KColors.Surface,
    errorContainer = KColors.ErrorContainer,
    onErrorContainer = KColors.Error,
    outline = KColors.Outline,
    outlineVariant = KColors.OutlineVariant,
    scrim = KColors.Ink,
    surfaceBright = KColors.Surface,
    surfaceDim = KColors.ScreenBackground,
    surfaceContainerLowest = KColors.Surface,
    surfaceContainerLow = KColors.Surface,
    surfaceContainer = KColors.Surface,
    surfaceContainerHigh = KColors.Surface,
    surfaceContainerHighest = KColors.Surface,
)

private val KMaterialShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = KShapes.Input,
    medium = KShapes.Card,
    large = KShapes.FeatureCard,
    extraLarge = KShapes.FeatureCard,
)

/** Single light theme by design (no dark mode, no dynamic colour). */
@Composable
fun KirvanaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KColorScheme,
        typography = KTypography,
        shapes = KMaterialShapes,
        content = content,
    )
}
