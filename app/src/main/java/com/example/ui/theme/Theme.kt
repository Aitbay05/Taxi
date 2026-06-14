package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = AccentAmber,
    onPrimary = CharcoalDark,
    primaryContainer = CardSlate,
    secondary = AccentAmberLight,
    onSecondary = CharcoalDark,
    background = CharcoalDark,
    surface = GrayBackground,
    onBackground = TextLight,
    onSurface = TextLight,
    error = SoftRed,
    outline = BorderSlate
)

private val LightColorScheme = lightColorScheme(
    primary = AccentAmber,
    onPrimary = LightText,
    primaryContainer = LightSurface,
    secondary = AccentAmberLight,
    onSecondary = LightText,
    background = LightBg,
    surface = LightSurface,
    onBackground = LightText,
    onSurface = LightText,
    error = SoftRed,
    outline = LightCardBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Set to false to enforce branded taxi amber styling
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
