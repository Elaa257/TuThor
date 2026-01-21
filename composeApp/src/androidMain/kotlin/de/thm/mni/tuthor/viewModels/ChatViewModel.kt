package de.thm.mni.tuthor.viewModels

import androidx.lifecycle.SavedStateHandle
import de.thm.mni.tuthor.types.Chat
import de.thm.mni.tuthor.types.Message
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/*TODO: replace*/
class ChatViewModel(
    savedStateHandle: SavedStateHandle
) : BaseViewModel() {

    private val chatId: Int = checkNotNull(
        savedStateHandle["chatId"]
    )
    private val _messages = MutableStateFlow (
            listOf(
                Message(1, 1, 2,"We're no strangers to love", "12:00"),
                Message(1, 1, 1, "You know the rules and so do I", "12:00"),
                Message(1, 1, 2, "A full commitment's what I'm thinkin' of\nYou wouldn't get this from any other guy",  "12:00"),
                Message(
                    1, 1, 1,
                    "I just wanna tell you how I'm feeling\nGotta make you understand",
                    "12:00"
                ),
                Message(1, 1, 2,"Never gonna give you up, never gonna let you down\nNever gonna run around and desert you", "12:00"),
            )
        )

    private val _chat = MutableStateFlow (
        Chat(
            id = 1,
            user1Id = 1,
            user2Id = 2,
            messages = _messages.value
        )
    )
    val chat: StateFlow<Chat> = _chat

    fun sendMessage(text: String, time: String) {
        val updated = _messages.value + Message(1, 1, 1, text, time)
        _chat.value = _chat.value.copy(messages = updated)
    }
}