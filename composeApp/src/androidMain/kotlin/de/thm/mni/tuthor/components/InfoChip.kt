package de.thm.mni.tuthor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import de.thm.mni.tuthor.theme.purpleAccent

@Composable
fun InfoChip(
    text: String,
    color: Color = purpleAccent
) {
    Box(
        modifier = Modifier
            .background(
                color = color,
                shape = MaterialTheme.shapes.extraLarge
            )
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        TuThorText(
            text = text,
            style = MaterialTheme.typography.labelSmall
        )
    }
}
