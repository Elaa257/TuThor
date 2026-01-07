package de.thm.mni.tuthor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.thm.mni.tuthor.theme.TuThorCards
import de.thm.mni.tuthor.theme.lightText

@Composable
fun SmallButton(
    text: String = "",
    backgroundColor: Color = TuThorCards,
    shape: CornerBasedShape = MaterialTheme.shapes.small,
    textColor: Color = lightText,
    fontSize: TextUnit = 14.sp,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .sizeIn(minWidth = 130.dp)
            .background(backgroundColor, shape)
            .padding(horizontal = 16.dp, vertical = 11.dp)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = fontSize
        )
    }
}
