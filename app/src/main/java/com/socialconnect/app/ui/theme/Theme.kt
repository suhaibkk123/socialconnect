package com.socialconnect.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Instagram-inspired Modern Dark/Light Palette
private val LightColors = lightColorScheme(
    primary = Color(0xFF000000), // Clean black for text/actions
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEFEFEF),
    onPrimaryContainer = Color(0xFF262626),
    secondary = Color(0xFF0095F6), // Instagram Blue
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF262626),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF262626),
    error = Color(0xFFED4956), // Instagram Red
    outline = Color(0xFFDBDBDB)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFF262626),
    onPrimaryContainer = Color(0xFFEFEFEF),
    secondary = Color(0xFF0095F6),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF121212),
    onSurface = Color(0xFFFFFFFF),
    error = Color(0xFFED4956),
    outline = Color(0xFF262626)
)

@Composable
fun SocialConnectTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
