package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val StoryCraftLightColors = lightColorScheme(
    primary = LeatherWarm,
    onPrimary = PaperCreamBg,
    primaryContainer = PostItButter,
    onPrimaryContainer = LeatherDark,
    secondary = BrassDark,
    onSecondary = Color.White,
    secondaryContainer = PostItMint,
    onSecondaryContainer = PaperMintInk,
    tertiary = RibbonCrimson,
    onTertiary = Color.White,
    background = PaperCreamBg,
    onBackground = PaperCreamInk,
    surface = PaperCreamBg,
    onSurface = PaperCreamInk,
    surfaceVariant = PaperSepiaBg,
    onSurfaceVariant = PaperSepiaInk,
    outline = PaperCreamLine
)

private val StoryCraftDarkColors = darkColorScheme(
    primary = BrassGold,
    onPrimary = LeatherDark,
    primaryContainer = LeatherWarm,
    onPrimaryContainer = PaperCreamBg,
    secondary = PaperMintLine,
    onSecondary = PaperNightBg,
    background = PaperNightBg,
    onBackground = PaperNightInk,
    surface = Color(0xFF171A1E),
    onSurface = PaperNightInk,
    surfaceVariant = Color(0xFF21252B),
    onSurfaceVariant = PaperNightInk,
    outline = PaperNightLine
)

@Composable
fun StoryCraftTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) StoryCraftDarkColors else StoryCraftLightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = StoryCraftTypography,
        content = content
    )
}
