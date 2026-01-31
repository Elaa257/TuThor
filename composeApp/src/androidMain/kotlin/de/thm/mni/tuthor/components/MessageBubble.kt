package de.thm.mni.tuthor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.thm.mni.tuthor.R
import de.thm.mni.tuthor.dto.Message
import de.thm.mni.tuthor.dto.Status
import de.thm.mni.tuthor.util.ChipIcon
import de.thm.mni.tuthor.util.MarkdownText
import de.thm.mni.tuthor.util.formatTimeForDisplay

@Composable
fun MessageBubble(
    message: Message,
    currentUserId: Int,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    val isSender = message.sender == currentUserId

    val backgroundColor = if(isSender) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary
    val alignment = if (isSender) Alignment.End else Alignment.Start

    Column(
        horizontalAlignment = alignment
    ) {
        Row (
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (isSender) Arrangement.End else Arrangement.Start
        ) {
            Box(
                modifier = Modifier.widthIn(min = 35.dp,max = 280.dp)
                    .background(backgroundColor, if (isSender) ChatBubbleShape.End else ChatBubbleShape.Start)
                    .padding(12.dp)
            ) {

                if (message.request != null) {
                    val (statusText, icon) = when(message.request!!.status) {
                        Status.PENDING -> "Noch nicht angenommen" to ChipIcon.Drawable(R.drawable.schedule, MaterialTheme.colorScheme.onPrimaryContainer)
                        Status.ACCEPTED -> "Anfrage angenommen" to ChipIcon.Vector(Icons.Default.CheckCircle, MaterialTheme.colorScheme.primary)
                        Status.REJECTED -> "Anfrage abgelehnt" to ChipIcon.Vector(Icons.Default.Close, MaterialTheme.colorScheme.onPrimaryContainer)
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        MarkdownText(text = message.content)
                        Spacer(modifier = Modifier.height(18.dp))
                        if (!isSender) {
                            if(message.request!!.status != Status.PENDING) {
                                InfoChip(
                                    text = statusText,
                                    icon = icon,
                                    textColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    color = MaterialTheme.colorScheme.primaryContainer)

                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SmallButton(
                                        text = "Ablehnen",
                                        backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.weight(1f),
                                        padding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
                                        textColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        onClick = onDecline
                                    )
                                    SmallButton(
                                        text = "Annehmen",
                                        modifier = Modifier.weight(1f),
                                        padding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
                                        backgroundColor = MaterialTheme.colorScheme.primary,
                                        textColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        onClick = onAccept
                                    )
                                }

                            }
                        } else {
                            InfoChip(
                                text = statusText,
                                icon = icon,
                                textColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                color = MaterialTheme.colorScheme.primaryContainer)
                        }
                    }

                } else {
                    Text(
                        text = message.content,
                        fontSize = MaterialTheme.typography.bodySmall.fontSize
                    )
                }
            }
        }
        Text(
            text = formatTimeForDisplay(message.timeStamp),
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

private val ChatBubbleShape = object {
    val Start = RoundedCornerShape(
        topStart = 18.dp,
        topEnd = 18.dp,
        bottomStart = 4.dp,
        bottomEnd = 18.dp
    )

    val End = RoundedCornerShape(
        topStart = 18.dp,
        topEnd = 18.dp,
        bottomStart = 18.dp,
        bottomEnd = 4.dp
    )
}