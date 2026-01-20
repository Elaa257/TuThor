package de.thm.mni.tuthor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

@Composable
fun SmallButton(
    text: String = "",
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    shape: CornerBasedShape = MaterialTheme.shapes.small,
    textColor: Color = MaterialTheme.colorScheme.onPrimary,
    style: TextStyle = MaterialTheme.typography.labelSmall,
    padding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 11.dp),
    onClick: () -> Unit,
    icon: @Composable (() -> Unit)? = null,
    enabled: Boolean = true, /*TODO: add enabled/disabled look*/
    elevation: ButtonElevation = ButtonDefaults.elevatedButtonElevation(defaultElevation = 4.dp, pressedElevation = 8.dp)
) {
    Box(
        modifier = Modifier
            .sizeIn(minWidth = 130.dp)
            .background(backgroundColor, shape)
            .padding(padding)
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                color = textColor,
                style = style,
            )
            if (icon != null) {
                Spacer(modifier = Modifier.width(6.dp))
                icon()
            }
        }
    }
}
