package de.thm.mni.tuthor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import de.thm.mni.tuthor.theme.TuThorCards
import de.thm.mni.tuthor.theme.lightText

@Composable
fun SmallButton(
    text: String = "Beliebiges Fach",
    backgroundColor: Color = TuThorCards,
    textColor: Color = lightText,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .sizeIn(minWidth = 130.dp)
            .background(backgroundColor, RoundedCornerShape(4.dp))
            .padding(horizontal = 16.dp, vertical = 11.dp)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
        )
    }
}
