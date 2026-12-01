package dev.daigno.scorched.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private val DarkColorScheme = darkColorScheme(
    primary = DarkPotteryPalette.brand,
    onPrimary = DarkPotteryPalette.brandInk,
    background = DarkPotteryPalette.background,
    onBackground = DarkPotteryPalette.ink,
    surface = DarkPotteryPalette.surface,
    onSurface = DarkPotteryPalette.ink,
    outline = DarkPotteryPalette.border
)

private val LightColorScheme = lightColorScheme(
    primary = LightPotteryPalette.brand,
    onPrimary = LightPotteryPalette.brandInk,
    background = LightPotteryPalette.background,
    onBackground = LightPotteryPalette.ink,
    surface = LightPotteryPalette.surface,
    onSurface = LightPotteryPalette.ink,
    outline = LightPotteryPalette.border
)

@Composable
fun ScorchedEarthTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    CompositionLocalProvider(LocalPotteryColors provides potteryColorsFor(darkTheme)) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
