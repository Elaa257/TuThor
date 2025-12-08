package de.thm.mni.tuthor.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import de.thm.mni.tuthor.theme.TuThorCards
import de.thm.mni.tuthor.theme.focusedContainer
import de.thm.mni.tuthor.theme.lightText
import de.thm.mni.tuthor.theme.turquoiseAccent

@Composable
fun TuThorTextField(
    value: String,
    onValueChange: (String) -> Unit,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        visualTransformation = visualTransformation,
        trailingIcon = trailingIcon,
        colors = TextFieldDefaults.colors(
            unfocusedContainerColor = TuThorCards,
            focusedContainerColor = focusedContainer,
            unfocusedIndicatorColor = Color.Transparent,
            focusedIndicatorColor = turquoiseAccent,
            focusedTextColor = lightText,
            unfocusedTextColor = lightText,
            cursorColor = turquoiseAccent
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(55.dp),
        shape = RoundedCornerShape(12.dp)
    )
}