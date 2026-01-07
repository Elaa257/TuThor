package de.thm.mni.tuthor.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import de.thm.mni.tuthor.theme.TuThorBackground
import de.thm.mni.tuthor.theme.lightText
import de.thm.mni.tuthor.theme.tuThorGrey

@Composable
fun TuThorMenu(
    menuItems: List<String> = listOf(""),
    onMenuItemClick: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { expanded = !expanded }) {
            Icon(
                imageVector = Icons.Default.Menu,
                contentDescription = "Menü",
                tint = lightText,
                modifier = Modifier
                    .size(32.dp)
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = MaterialTheme.shapes.small,
            containerColor = TuThorBackground
        ) {
            menuItems.forEachIndexed { index, label ->
                if (index > 0) {
                    HorizontalDivider(color = tuThorGrey)
                }
                DropdownMenuItem(
                    text = {
                        Text(
                            label,
                            style = MaterialTheme.typography.bodyLarge
                    ) },
                    onClick = {
                        expanded = false
                        onMenuItemClick(label)
                    }
                )
            }
        }
    }
}