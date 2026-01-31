package de.thm.mni.tuthor.util

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource

sealed interface ChipIcon {
    @Composable
    fun Render(modifier: Modifier = Modifier)

    data class Vector(val imageVector: ImageVector, val color: Color) : ChipIcon {
        @Composable
        override fun Render(modifier: Modifier) {
            Icon(imageVector = imageVector, contentDescription = null, tint = color, modifier = modifier)
        }
    }

    data class Drawable(val drawableRes: Int, val color: Color) : ChipIcon {
        @Composable
        override fun Render( modifier: Modifier) {
            Icon(
                painter = painterResource(drawableRes),
                contentDescription = null,
                tint = color,
                modifier = modifier
            )
        }
    }
}