package com.parcelpilot.driver.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = PilotOrangeDark,
    onPrimary = PilotWhite,
    secondary = PilotBlack,
    onSecondary = PilotWhite,
    background = PilotBackground,
    onBackground = PilotText,
    surface = PilotSurface,
    onSurface = PilotText,
    outline = PilotBorder,
    error = PilotRed
)

private val DarkColorScheme = darkColorScheme(
    primary = PilotOrange,
    onPrimary = PilotBlack,
    secondary = PilotOrangeLight,
    background = PilotBlack,
    onBackground = PilotWhite,
    surface = PilotCharcoal,
    onSurface = PilotWhite,
    error = PilotRed
)

@Composable
fun ParcelPilotTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) {
            DarkColorScheme
        } else {
            LightColorScheme
        },
        typography = Typography,
        content = content
    )
}
