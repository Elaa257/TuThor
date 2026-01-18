package de.thm.mni.tuthor.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.thm.mni.tuthor.types.SelectableItem
import de.thm.mni.tuthor.types.SelectionType

@Composable
fun FilterItem (
    navController: NavController,
    name: String,
    buttonText: String = "aus Liste auswählen",
    selectedOptions: List<SelectableItem>,
    filterType: SelectionType,
    chipColor: Color = MaterialTheme.colorScheme.secondary
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 25.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TuThorText(
                text = name,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .clickable { navController.navigate("filter_details/${filterType}") }
            ) {
                TuThorText(
                    text = buttonText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        textDecoration = TextDecoration.Underline
                    )
                )
            }
        }
        if (selectedOptions.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(top = 15.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                selectedOptions.forEach { option ->
                    InfoChip(
                        text = option.name,
                        color = chipColor
                    )
                }
            }
        }
    }}