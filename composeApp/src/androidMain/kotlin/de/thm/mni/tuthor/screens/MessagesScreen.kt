package de.thm.mni.tuthor.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.thm.mni.tuthor.components.SmallProfileImage
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.components.TuThorTopBar
import de.thm.mni.tuthor.types.ChatUiModel
import de.thm.mni.tuthor.types.Message

/*TODO: Replace*/
val testmessage = Message(
    1,
    1,
    2,
    "Never gonna give you up, never gonna let you down\nNever gonna run around and desert you",
    "12:00"
)

@Composable
fun MessagesScreen(
    onChatClick: (Int) -> Unit,
    //chatViewModel: ChatViewModel = koinViewModel()
) {
    //val chats = chatViewModel.chats.collectAsState().value
    //val receivers by chatViewModel.receivers.collectAsState()

    val chats : List<ChatUiModel> = listOf(
        ChatUiModel(1,user1Id = 1, user2Id = 2, listOf(testmessage)),
        ChatUiModel(2, user1Id = 1, user2Id = 2,listOf(testmessage)),
        ChatUiModel(3, user1Id = 1, user2Id = 2,listOf(testmessage)),
        ChatUiModel(4, user1Id = 1, user2Id = 2,listOf(testmessage)),
    )

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        TuThorTopBar(
            text = "Chats"
        )

        LazyColumn(
            modifier = Modifier.padding(11.dp)
        ) {
            itemsIndexed(chats) { index, chat ->

                //receivers[chat.id]?.let { receiver ->}

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {onChatClick(chat.id)}
                            .padding(start = 8.dp, end = 8.dp, top = 16.dp, bottom = 16.dp)
                    ) {

                        SmallProfileImage()

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(
                            modifier = Modifier
                                .padding(top = 12.dp, bottom = 14.dp)
                        ) {
                            TuThorText(
                                text = "Test",
                                style = MaterialTheme.typography.titleMedium,
                            )

                            Text(
                                text = chat.messages.first().text,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 10.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (index < chats.lastIndex) {
                        HorizontalDivider(
                            thickness = 2.dp,
                        )
                    }
                }

        }
    }
}