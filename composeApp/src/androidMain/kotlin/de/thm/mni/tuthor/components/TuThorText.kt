package de.thm.mni.tuthor.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import de.thm.mni.tuthor.theme.lightText

@Composable
fun TuThorText(
    text: String = "",
    textColor: Color = lightText,
    fontSize: TextUnit = 15.sp,
) {
    Text(
        text = text,
        color = textColor,
        fontSize = fontSize,
        fontWeight = FontWeight.Medium
    )
}