package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = LuxuryBlack,
    primaryContainer = GoldDark,
    onPrimaryContainer = Color.White,
    secondary = Color.White,
    onSecondary = LuxuryBlack,
    secondaryContainer = LuxuryLightGrey,
    onSecondaryContainer = Color.White,
    background = LuxuryBlack,
    onBackground = WarmWhite,
    surface = LuxuryDarkGrey,
    onSurface = WarmWhite,
    surfaceVariant = LuxuryLightGrey,
    onSurfaceVariant = WarmWhite,
    outline = GoldPrimary,
    error = AccentRed,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = GoldDark,
    onPrimary = Color.White,
    primaryContainer = GoldPrimary,
    onPrimaryContainer = LuxuryBlack,
    secondary = LuxuryBlack,
    onSecondary = Color.White,
    secondaryContainer = LightBorder,
    onSecondaryContainer = LuxuryBlack,
    background = WarmWhite,
    onBackground = LuxuryBlack,
    surface = Color.White,
    onSurface = LuxuryBlack,
    surfaceVariant = SandCream,
    onSurfaceVariant = LuxuryBlack,
    outline = GoldDark,
    error = AccentRed,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Set to false to preserve the luxury black, white & gold theme
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
