package de.thm.mni.tuthor.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedCard
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import de.thm.mni.tuthor.theme.TuThorCards
import de.thm.mni.tuthor.theme.borderCards

@Composable
fun TuThorOutlinedCard(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    OutlinedCard(
        colors = CardDefaults.cardColors(
            containerColor = TuThorCards,
        ),
        border = BorderStroke(1.dp, borderCards)
    ) {
        Box(
            modifier = modifier.padding(12.dp),
            content = content
        )
    }
}