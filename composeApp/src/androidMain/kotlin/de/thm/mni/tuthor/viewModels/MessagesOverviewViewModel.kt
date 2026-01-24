package de.thm.mni.tuthor.viewModels

import de.thm.mni.tuthor.repositories.ChatRepo
import de.thm.mni.tuthor.types.ChatUiModel
import de.thm.mni.tuthor.types.Message
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

val testmessage = Message(
    1,
    1,
    2,
    "Never gonna give you up, never gonna let you down\nNever gonna run around and desert you",
    "12:00"
)

class MessagesOverviewViewModel (
    private val chatRepository: ChatRepo
) : BaseViewModel() {

    private val _chats = MutableStateFlow (
        listOf(
            ChatUiModel(1,user1Id = 1, user2Id = 2, listOf(testmessage)),
            ChatUiModel(2, user1Id = 1, user2Id = 2,listOf(testmessage)),
            ChatUiModel(3, user1Id = 1, user2Id = 2,listOf(testmessage)),
            ChatUiModel(4, user1Id = 1, user2Id = 2,listOf(testmessage)),
        )
    )

    val chats: StateFlow<List<ChatUiModel>> = _chats

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {

    }

}