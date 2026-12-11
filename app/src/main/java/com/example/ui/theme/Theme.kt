package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val VbaLightColorScheme = lightColorScheme(
    primary = VbaNavy,
    onPrimary = VbaWhite,
    primaryContainer = VbaChipBg,
    onPrimaryContainer = VbaChipText,
    secondary = VbaOrange,
    onSecondary = VbaWhite,
    secondaryContainer = VbaOrangeLight,
    onSecondaryContainer = VbaTextPrimary,
    tertiary = VbaGreen,
    onTertiary = VbaWhite,
    tertiaryContainer = VbaGreenLight,
    onTertiaryContainer = VbaTextPrimary,
    background = VbaPageBackground,
    onBackground = VbaTextPrimary,
    surface = VbaWhite,
    onSurface = VbaTextPrimary,
    surfaceVariant = VbaStatBg,
    onSurfaceVariant = VbaTextSecondary,
    outline = VbaBorder,
    outlineVariant = VbaChipBorder
)

@Composable
fun VbaAppTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = VbaLightColorScheme,
        typography = AppTypography,
        content = content
    )
}
