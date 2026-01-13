package de.thm.mni.tuthor.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColors = darkColorScheme(
    primary = turquoiseAccent, // Buttons & Hauptakzentfarbe
    onPrimary = lightText,

    secondary = purpleAccent, // sekundäre Akzente
    onSecondary = secondLightText, // Hinweise etc.

    secondaryContainer = focusedContainer, // fokussierte Inputs

    tertiary = darkBlueAccent, // tertiäre Akzente
    onTertiary = darkDetails,

    tertiaryContainer = tuThorGrey,
    onTertiaryContainer = darkText,

    background = TuThorBackground, // Hintergrund
    onBackground = lightText,

    surface = TuThorCards, // Cards

    outline = borderCards,
    primaryContainer = secondLevelCard
)

@Composable
fun TuThorTheme(
    content: @Composable () -> Unit
) {
    val colors = DarkColors

    MaterialTheme(
        colorScheme = colors,
        typography = AppTypography,
        shapes = TuThorShapes,
        content = content
    )
}
