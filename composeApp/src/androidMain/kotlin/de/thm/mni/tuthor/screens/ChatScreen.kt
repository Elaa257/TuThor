package de.thm.mni.tuthor.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import de.thm.mni.tuthor.components.ChatInput
import de.thm.mni.tuthor.components.ClearSearchOnEnter
import de.thm.mni.tuthor.components.MessageBubble
import de.thm.mni.tuthor.components.TuThorTopBar
import de.thm.mni.tuthor.viewModels.ChatViewModel


/*TODO: use real data*/
@Composable
fun ChatScreen(
    chatViewModel: ChatViewModel,
    onBack: () -> Unit
) {
    ClearSearchOnEnter()

    val messages = chatViewModel.messages.collectAsState().value
    val currentUser = chatViewModel.user.collectAsState().value

    LaunchedEffect(Unit) {
        chatViewModel.loadMessages()
    }

    Column(
        modifier = Modifier
            .fillMaxSize().padding(horizontal = 5.dp)
    ) {
        TuThorTopBar(
            text = "Rick", /*TODO get name*/
            onIconClick = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(0.8f).padding(horizontal = 12.dp, vertical = 10.dp),
            reverseLayout = false
        ) {
            messages?.let { messages ->
                currentUser?.let { user ->
                    items(messages) { message ->
                        MessageBubble(message, user.id)
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
        }

        ChatInput { text ->
            chatViewModel.sendMessage(text)
        }
    }
}
