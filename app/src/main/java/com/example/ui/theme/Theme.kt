package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CosmicColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = DeepSpaceBg,
    primaryContainer = NeonCyanSoft,
    onPrimaryContainer = NeonCyan,
    secondary = ElectricViolet,
    onSecondary = StarlightText,
    secondaryContainer = ElectricVioletSoft,
    onSecondaryContainer = StarlightText,
    tertiary = SolarGold,
    onTertiary = DeepSpaceBg,
    tertiaryContainer = SolarGoldSoft,
    onTertiaryContainer = SolarGold,
    background = DeepSpaceBg,
    onBackground = StarlightText,
    surface = CosmicSurface,
    onSurface = StarlightText,
    surfaceVariant = CosmicSurfaceElevated,
    onSurfaceVariant = MutedSlate,
    outline = CosmicCardBorder,
    error = ErrorCoral,
    onError = DeepSpaceBg,
    errorContainer = ErrorCoralSoft,
    onErrorContainer = ErrorCoral,
)

val VendyShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun VendyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CosmicColorScheme,
        typography = VendyTypography,
        shapes = VendyShapes,
        content = content,
    )
}
