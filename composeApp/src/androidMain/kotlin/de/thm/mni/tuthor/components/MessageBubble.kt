package de.thm.mni.tuthor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.thm.mni.tuthor.types.Message
import de.thm.mni.tuthor.util.formatTimeForDisplay

@Composable
fun MessageBubble(message: Message, currentUserId: Int) {
    val backgroundColor = if(message.sender == currentUserId) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary
    val alignment = if (message.sender == currentUserId) Alignment.End else Alignment.Start

    Column(
        horizontalAlignment = alignment,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(0.9f)
                .background(backgroundColor, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Text(
                text = message.content,
                fontSize = 16.sp
            )
        }
        Text(
            text = formatTimeForDisplay(message.timeStamp),
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}