package com.jashmadhani.gymtracker.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// App accent colors (matching iOS)
val GymGreen = Color(0xFF22C55E)
val GymRed = Color(0xFFEF4444)
val GymOrange = Color(0xFFF59E0B)
val GymBlue = Color(0xFF3B82F6)

/** Parse a hex color string like "#3B82F6" into a Compose Color. */
fun String.toComposeColor(): Color {
    val hex = removePrefix("#")
    return Color(android.graphics.Color.parseColor("#$hex"))
}

/** Progress bar / remaining indicator color. */
fun progressColor(remaining: Int, total: Int): Color {
    if (total <= 0) return GymGreen
    val ratio = remaining.toFloat() / total.toFloat()
    return when {
        ratio > 0.5f -> GymGreen
        ratio > 0.25f -> GymOrange
        else -> GymRed
    }
}

// Material 3 color schemes
private val DarkColorScheme = darkColorScheme(
    primary = GymBlue,
    secondary = GymGreen,
    tertiary = GymOrange,
)

private val LightColorScheme = lightColorScheme(
    primary = GymBlue,
    secondary = GymGreen,
    tertiary = GymOrange,
)

@Composable
fun GymTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Let enableEdgeToEdge() in MainActivity handle the system bars.
            // Just set the light/dark appearance for status bar icons.
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
