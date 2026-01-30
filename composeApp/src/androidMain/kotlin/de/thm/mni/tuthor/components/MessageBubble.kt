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
import de.thm.mni.tuthor.dto.Message
import de.thm.mni.tuthor.util.MarkdownText
import de.thm.mni.tuthor.util.formatTimeForDisplay

@Composable
fun MessageBubble(message: Message, currentUserId: Int) {
    val isSender = message.sender == currentUserId

    val backgroundColor = if(isSender) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary
    val alignment = if (isSender) Alignment.End else Alignment.Start

    Column(
        horizontalAlignment = alignment,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .background(backgroundColor, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {

            if (message.isRequest) {
                Column {
                    MarkdownText(text = message.content)
                    if (!isSender) {
                        //TODO ablehenen
                        SmallButton(
                            text = "Annehmen",
                            onClick = { }//viewModel.confirmBooking(message.id) }
                        )
                    } else {
                        //TODO: get sessionRequest
                        /*
                        val statusText = when(message.) {
                            "booking_request" -> "Noch nicht angenommen"
                            "booking_confirmed" -> "Anfrage angenommen"
                            else -> ""
                        }*/
                        val statusText = "Noch nicht angenommen"
                        TuThorText(text = statusText, textColor = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

            } else {
                Text(
                    text = message.content,
                    fontSize = 16.sp
                )
            }
        }
        Text(
            text = formatTimeForDisplay(message.timeStamp),
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}