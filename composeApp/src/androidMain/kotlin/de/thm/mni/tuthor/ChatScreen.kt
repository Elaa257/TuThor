package de.thm.mni.tuthor

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.thm.mni.tuthor.components.ChatInput
import de.thm.mni.tuthor.components.MessageBubble
import de.thm.mni.tuthor.components.TuThorTopBar
import de.thm.mni.tuthor.viewModels.ChatViewModel
import org.koin.androidx.compose.koinViewModel
import java.time.LocalTime
import java.time.format.DateTimeFormatter


@Composable
fun ChatScreen(
    navController: NavController,
    chatId: Int,
    chatViewModel: ChatViewModel = koinViewModel(),
) {
    val chat = chatViewModel.chat.collectAsState().value

    Column(
        modifier = Modifier
            .fillMaxSize().padding(horizontal = 5.dp)
    ) {
        TuThorTopBar(
            text = "Rick",
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Zurück",
                    modifier = Modifier
                        .size(30.dp)
                        .clickable {
                            navController.navigate("messages")
                        }
                )
            }
        )

        LazyColumn(
            modifier = Modifier.weight(0.8f).padding(horizontal = 12.dp, vertical = 10.dp),
            reverseLayout = false
        ) {
            items(chat.messages) { message ->
                MessageBubble(message)
                Spacer(modifier = Modifier.height(4.dp))
            }
        }

        ChatInput { text ->
            val currentTime = LocalTime.now()
                .format(DateTimeFormatter.ofPattern("HH:mm"))
            chatViewModel.sendMessage(text, currentTime)
        }
    }
}
