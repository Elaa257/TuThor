package de.thm.mni.tuthor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun TuThorButton(
    text: String = "Jetzt TuThor finden",
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    shape: CornerBasedShape = MaterialTheme.shapes.extraSmall,
    enabled: Boolean = true,
    maxWidth: Float = 0.8f,
    height: Dp = 52.dp,
    textColor: Color =
        if (enabled) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurfaceVariant,
    textStyle : TextStyle = MaterialTheme . typography . labelLarge,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth(maxWidth)
            .height(height)
            .shadow(
                elevation = 8.dp,
                shape = shape,
                clip = false
            )
            .background(
                color = if(enabled) backgroundColor else MaterialTheme.colorScheme.primaryContainer,
                shape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            style = textStyle,
        )
    }
}
