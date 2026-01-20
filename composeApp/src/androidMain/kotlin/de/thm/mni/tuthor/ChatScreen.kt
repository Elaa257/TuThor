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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.thm.mni.tuthor.components.ChatInput
import de.thm.mni.tuthor.components.MessageBubble
import de.thm.mni.tuthor.components.TuThorTopBar

data class Message(val text: String, val isSent: Boolean, val time: String)

@Composable
fun ChatScreen(
    navController: NavController,
    chatId: Int
) {
    var messages by remember {
        mutableStateOf(
            listOf(
                Message("We're no strangers to love", false, "12:00"),
                Message("You know the rules and so do I", true, "12:00"),
                Message("A full commitment's what I'm thinkin' of\nYou wouldn't get this from any other guy", false, "12:00"),
                Message("I just wanna tell you how I'm feeling\nGotta make you understand", true, "12:00"),
                Message("Never gonna give you up, never gonna let you down\nNever gonna run around and desert you", false, "12:00"),
            )
        )
    }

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
            items(messages) { message ->
                MessageBubble(message)
                Spacer(modifier = Modifier.height(4.dp))
            }
        }

        ChatInput { text ->
            messages = messages + Message(text, true, "12:00")
        }
    }
}
