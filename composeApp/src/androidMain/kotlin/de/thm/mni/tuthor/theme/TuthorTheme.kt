package de.thm.mni.tuthor.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Color(0xFF00C8FF),
    secondary = Color(0xFF3A3F48),
    background = Color(0xFF2A2E37),
    surface = Color(0xFF2A2E37),
    onPrimary = Color.White,
    onBackground = Color.White
)

@Composable
fun TuThorTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = AppTypography,
       // shapes = Shapes,
        content = content
    )
}
