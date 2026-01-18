package de.thm.mni.tuthor

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.components.TuThorTopBar
import de.thm.mni.tuthor.types.SelectableItem

@Composable
fun SelectionListScreen(
    title: String,
    items: List<SelectableItem>,
    selectedItems: List<SelectableItem>,
    onItemToggle: (SelectableItem) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TuThorTopBar(
            text = title,
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Zurück",
                    modifier = Modifier
                        .size(30.dp)
                        .clickable { onBack() }
                )
            },
            subScreen = true
        )

        LazyColumn {
            itemsIndexed(items) { _, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onItemToggle(item) }
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TuThorText(
                        text = item.name,
                        style = MaterialTheme.typography.bodyLarge
                    )

                    if (item in selectedItems) {
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                HorizontalDivider(
                    thickness = 2.dp,
                    color = MaterialTheme.colorScheme.tertiaryContainer
                )
            }
        }
    }
}
