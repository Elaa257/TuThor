package de.thm.mni.tuthor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import de.thm.mni.tuthor.theme.TuThorCards
import de.thm.mni.tuthor.theme.lightText

@Composable
fun TuThorButton(
    text: String = "Jetzt TuThor finden",
    backgroundColor: Color = TuThorCards,
    corners: Dp = 5.dp,
    textColor: Color = lightText,
    fontWeight: FontWeight = FontWeight.Bold,
    maxWidth: Float = 0.8f,
    height: Dp = 52.dp,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth(maxWidth)
            .height(height)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(corners),
                clip = false
            )
            .background(backgroundColor, RoundedCornerShape(corners))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 19.sp,
            fontWeight = fontWeight,
        )
    }
}
