package de.thm.mni.tuthor.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import de.thm.mni.tuthor.types.SelectableItem

@Composable
fun SkillCardColumn(
    modifier: Modifier = Modifier,
    title: String,
    items: List<SelectableItem>,
    color: Color = MaterialTheme.colorScheme.secondary,
    contentPadding: PaddingValues = PaddingValues(top = 10.dp, bottom = 25.dp, start = 10.dp, end = 10.dp),
    card: @Composable (modifier: Modifier, content: @Composable BoxScope.() -> Unit) -> Unit = { m, c ->
            TuThorCard(modifier = m, content = c)
        }
) {
    card(modifier) {
        Column(
            modifier = Modifier.fillMaxHeight().padding(contentPadding)
        ) {
            TuThorText(text = title, style = MaterialTheme.typography.bodyMedium)

            Spacer(modifier = Modifier.height(8.dp))
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth())
            {
                items.forEach { item ->
                    InfoChip(text = item.name, color = color)
                }
            }
        }
    }
}
