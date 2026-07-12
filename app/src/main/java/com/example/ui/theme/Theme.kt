package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = EduBlue,
    secondary = EduSky,
    tertiary = EduOrange,
    background = EduText,
    surface = EduNavy,
    onPrimary = EduWhite,
    onSecondary = EduWhite,
    onTertiary = EduWhite,
    onBackground = EduOffWhite,
    onSurface = EduOffWhite
)

private val LightColorScheme = lightColorScheme(
    primary = EduNavy,
    secondary = EduBlue,
    tertiary = EduOrange,
    background = EduOffWhite,
    surface = EduWhite,
    onPrimary = EduWhite,
    onSecondary = EduWhite,
    onTertiary = EduWhite,
    onBackground = EduText,
    onSurface = EduText
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // We disable dynamicColor to enforce brand identity (Navy/Orange/Blue)
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
