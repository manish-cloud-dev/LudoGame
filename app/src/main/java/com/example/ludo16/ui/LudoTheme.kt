package com.example.ludo16.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.ludo16.engine.PlayerColor

// Colorblind-friendly high-contrast tabletop palette
val LudoRed = Color(0xFFE53935)
val LudoGreen = Color(0xFF2E9E44)
val LudoYellow = Color(0xFFFBC02D)
val LudoBlue = Color(0xFF1E88E5)

fun PlayerColor.toComposeColor(): Color = when (this) {
    PlayerColor.RED -> LudoRed
    PlayerColor.GREEN -> LudoGreen
    PlayerColor.YELLOW -> LudoYellow
    PlayerColor.BLUE -> LudoBlue
}

private val DarkTableScheme = darkColorScheme(
    background = Color(0xFF161412),      // OLED Matte Walnut Felt
    surface = Color(0xFF24201C),
    surfaceVariant = Color(0xFF332D27),
    primary = Color(0xFFFFB74D),
    onBackground = Color(0xFFF5EFE6),
    onSurface = Color(0xFFF5EFE6)
)

private val LightTableScheme = lightColorScheme(
    background = Color(0xFFEFE6D5),      // Warm Daylight Wood Tabletop
    surface = Color(0xFFFFFBF2),
    surfaceVariant = Color(0xFFE2D5BE),
    primary = Color(0xFFD84315),
    onBackground = Color(0xFF261E18),
    onSurface = Color(0xFF261E18)
)

@Composable
fun Ludo16Theme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkTableScheme else LightTableScheme,
        content = content
    )
}

