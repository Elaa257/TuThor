package de.thm.mni.tuthor.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import de.thm.mni.tuthor.theme.TuThorCards
import de.thm.mni.tuthor.theme.borderCards

@Composable
fun TuThorOutlinedCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable BoxScope.() -> Unit
) {
    OutlinedCard(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = TuThorCards,
        ),
        border = BorderStroke(0.5.dp, borderCards),
        shape = MaterialTheme.shapes.large
    ) {
        Box(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}