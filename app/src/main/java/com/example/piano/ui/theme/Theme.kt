package com.example.piano.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = PianoGold,
    onPrimary = PianoWoodDark,
    primaryContainer = PianoWoodLight,
    onPrimaryContainer = PianoGoldLight,
    secondary = PianoGoldLight,
    onSecondary = PianoWoodDark,
    background = DarkBackground,
    onBackground = PianoGoldLight,
    surface = DarkSurface,
    onSurface = PianoGoldLight,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = PianoGoldLight
)

@Composable
fun PianoTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
