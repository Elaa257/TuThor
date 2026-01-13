package de.thm.mni.tuthor.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

val TuThorDarkColorScheme = darkColorScheme(

    // Primary
    primary = turquoiseAccent,
    onPrimary = lightText,
    primaryContainer = tuThorGrey,
    onPrimaryContainer = darkText,

    // Secondary
    secondary = purpleAccent,
    onSecondary = lightText,
    secondaryContainer = secondLevelCard,
    onSecondaryContainer = lightText,

    // Tertiary
    tertiary = darkBlueAccent,
    onTertiary = lightText,
    tertiaryContainer = lightDivider,

    // Background & Surface
    background = TuThorBackground,
    onBackground = lightText,

    surface = TuThorCards,
    onSurface = lightText,
    surfaceVariant = secondLevelCard,
    onSurfaceVariant = lightTextSecondary,

    surfaceContainer = TuThorCards,

    // Borders & outlines
    outline = borderCards,
    outlineVariant = darkText
)

@Composable
fun TuThorTheme(
    content: @Composable () -> Unit
) {
    val colors = TuThorDarkColorScheme

    MaterialTheme(
        colorScheme = colors,
        typography = AppTypography,
        shapes = TuThorShapes,
        content = content
    )
}
