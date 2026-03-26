package com.example.dexify.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DexifyColorScheme = darkColorScheme(
    primary = DS.Colors.accent,
    secondary = DS.Colors.accentLight,
    tertiary = DS.Colors.success,
    background = DS.Colors.background,
    surface = DS.Colors.surface,
    onPrimary = DS.Colors.textPrimary,
    onSecondary = DS.Colors.textPrimary,
    onTertiary = DS.Colors.textPrimary,
    onBackground = DS.Colors.textPrimary,
    onSurface = DS.Colors.textPrimary,
)

@Composable
fun DexifyTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = DS.Colors.background.toArgb()
            window.navigationBarColor = DS.Colors.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = DexifyColorScheme,
        content = content
    )
}
