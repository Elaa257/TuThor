package de.thm.mni.tuthor.util

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity

@Composable
fun rememberImeVisible(): Boolean {
    val imeInsets = WindowInsets.ime
    return imeInsets.getBottom(LocalDensity.current) > 0
}
