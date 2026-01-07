package de.thm.mni.tuthor.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColors = darkColorScheme(
    primary = turquoiseAccent,
    secondary = purpleAccent,
    background = TuThorBackground,
    surface = darkBlueAccent,
    onPrimary = lightText,
    onBackground = lightText
)

@Composable
fun TuThorTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = AppTypography,
        shapes = TuThorShapes,
        content = content
    )
}
