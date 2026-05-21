package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = HighDensityPrimary,
    onPrimary = HighDensityOnPrimary,
    primaryContainer = HighDensityPrimaryContainer,
    onPrimaryContainer = HighDensityOnPrimaryContainer,
    secondaryContainer = HighDensitySecondaryContainer,
    onSecondaryContainer = HighDensityOnSecondaryContainer,
    background = HighDensityBackground,
    onBackground = HighDensityOnBackground,
    surface = HighDensitySurface,
    onSurface = HighDensityOnSurface,
    outline = HighDensityOutline
)

private val LightColorScheme = lightColorScheme(
    primary = HighDensityLightPrimary,
    onPrimary = HighDensityLightOnPrimary,
    primaryContainer = HighDensityLightPrimaryContainer,
    onPrimaryContainer = HighDensityLightOnPrimaryContainer,
    secondaryContainer = HighDensityLightSecondaryContainer,
    onSecondaryContainer = HighDensityLightOnSecondaryContainer,
    background = HighDensityLightBackground,
    onBackground = HighDensityLightOnBackground,
    surface = HighDensityLightSurface,
    onSurface = HighDensityLightOnSurface,
    outline = HighDensityLightOutline
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean,
    dynamicColor: Boolean = false, // Set to false so High Density theme colors take direct effect
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
