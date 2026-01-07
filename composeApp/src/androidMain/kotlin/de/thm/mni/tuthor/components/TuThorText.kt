package de.thm.mni.tuthor.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import de.thm.mni.tuthor.theme.lightText

@Composable
fun TuThorText(
    text: String = "",
    textColor: Color = lightText,
    style: TextStyle = MaterialTheme.typography.bodySmall,
    textAlign: TextAlign = TextAlign.Start
) {
    Text(
        text = text,
        color = textColor,
        style = style,
        textAlign = textAlign
    )
}