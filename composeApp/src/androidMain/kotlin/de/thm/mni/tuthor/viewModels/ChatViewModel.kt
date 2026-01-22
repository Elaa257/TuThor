package de.thm.mni.tuthor.viewModels

import androidx.lifecycle.SavedStateHandle
import de.thm.mni.tuthor.repos.UserRepositoryImpl
import de.thm.mni.tuthor.types.ChatUiModel
import de.thm.mni.tuthor.types.Message
import de.thm.mni.tuthor.types.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/*TODO: replace*/
class ChatViewModel(
    savedStateHandle: SavedStateHandle,
    private val userRepository: UserRepositoryImpl,
) : BaseViewModel() {

    private val _receivers = MutableStateFlow<Map<Int, User>>(emptyMap())

    val receivers: StateFlow<Map<Int, User>> = _receivers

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
        ChatUiModel(
            id = chatId,
            user1Id = 1,
            user2Id = 2,
            messages = _messages.value
        )
    )
    val chat: StateFlow<ChatUiModel> = _chat

    private val _chats = MutableStateFlow (
        listOf(
        ChatUiModel(1, user1Id = 1, user2Id = 2, messages = _messages.value),
        ChatUiModel(2, user1Id = 1, user2Id = 2, messages = _messages.value),
        ChatUiModel(3, user1Id = 1, user2Id = 2, messages = _messages.value),
        ChatUiModel(4, user1Id = 1, user2Id = 2, messages = _messages.value))
    )

    val chats: StateFlow<List<ChatUiModel>> = _chats

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    /*
    init {
        collectAndLoadIntoMap(
            source = _chats,
            keySelector = { chat -> chat.id },
            loader = { chat -> userRepository.getUser(chat.user2Id) },
            target = _receivers,
            onError = {
                _errorMessage.value = "Empfänger konnte nicht geladen werden"
            }
        )
    }*/

    fun sendMessage(text: String, time: String) {
        val updated = _messages.value + Message(1, 1, 1, text, time)
        _chat.value = _chat.value.copy(messages = updated)
    }
}