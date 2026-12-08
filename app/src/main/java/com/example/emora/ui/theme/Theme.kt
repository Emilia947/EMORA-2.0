package com.example.emora.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val EmoraLightColorScheme = lightColorScheme(
    primary = EmoraPurple,
    onPrimary = EmoraWhite,
    secondary = EmoraMint,
    onSecondary = EmoraText,
    background = EmoraBackground,
    onBackground = EmoraText,
    surface = EmoraWhite,
    onSurface = EmoraText,
    surfaceVariant = EmoraPurpleLight,
    onSurfaceVariant = EmoraSecondaryText
)

private val EmoraDarkColorScheme = darkColorScheme(
    primary = EmoraPurpleLight,
    onPrimary = EmoraText,
    secondary = EmoraMint,
    onSecondary = EmoraText,
    background = Color(0xFF15131B),
    onBackground = Color(0xFFF4F0FA),
    surface = Color(0xFF211E29),
    onSurface = Color(0xFFF4F0FA),
    surfaceVariant = Color(0xFF342F42),
    onSurfaceVariant = Color(0xFFC6BED2)
)

@Composable
fun EMORATheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) EmoraDarkColorScheme else EmoraLightColorScheme,
        content = content
    )
}
