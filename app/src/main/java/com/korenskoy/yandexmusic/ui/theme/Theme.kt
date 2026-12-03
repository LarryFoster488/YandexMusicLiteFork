package com.korenskoy.yandexmusic.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import com.korenskoy.yandexmusic.presentation.hifi.HiFiPalette
import com.korenskoy.yandexmusic.presentation.hifi.LocalHiFiPalette

// Monochrome Hi-Fi Material fallback schemes matching dark and light palettes
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFCF84),
    secondary = Color(0xFFE6C29A),
    tertiary = Color(0xFFD8BFFF),
    background = Color.Black,
    surface = Color(0xFF111216),
    primaryContainer = Color(0xFF59401C),
    onPrimaryContainer = Color(0xFFFFDFAE),
    secondaryContainer = Color(0xFF513A24),
    onSecondaryContainer = Color(0xFFFFE1BC),
    surfaceVariant = Color(0xFF25232A),
    onSurfaceVariant = Color(0xFFD2C8C0),
    outline = Color(0xFF8F8177),
    onPrimary = Color(0xFF11131A),
    onSecondary = Color(0xFF11131A),
    onTertiary = Color(0xFF11131A),
    onBackground = LightText,
    onSurface = LightText,
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF80551D),
    secondary = Color(0xFF76583B),
    tertiary = Color(0xFF705395),
    primaryContainer = Color(0xFFFFDDA9),
    onPrimaryContainer = Color(0xFF2D1900),
    secondaryContainer = Color(0xFFFFDDB8),
    onSecondaryContainer = Color(0xFF2D190B),
    background = Color(0xFFE6E8EE),
    surface = Color(0xFFF3F5FA),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF11131A),
    onSurface = Color(0xFF11131A),
)

@Composable
fun YandexMusicTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) HiFiPalette.Dark else HiFiPalette.Light
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalHiFiPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = Shapes(
                extraSmall = RoundedCornerShape(8.dp),
                small = RoundedCornerShape(12.dp),
                medium = RoundedCornerShape(18.dp),
                large = RoundedCornerShape(24.dp),
                extraLarge = RoundedCornerShape(30.dp)
            ),
            content = content
        )
    }
}