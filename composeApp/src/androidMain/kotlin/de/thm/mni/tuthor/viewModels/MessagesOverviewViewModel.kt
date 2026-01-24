package de.thm.mni.tuthor.viewModels

import de.thm.mni.tuthor.repositories.ChatRepo
import de.thm.mni.tuthor.types.ChatViewResponseDTO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MessagesOverviewViewModel (
    private val chatRepository: ChatRepo
) : BaseViewModel() {

    private val _chats = MutableStateFlow<List<ChatViewResponseDTO>?>(emptyList())

    val chats: StateFlow<List<ChatViewResponseDTO>?> = _chats

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadItem(
            loader = chatRepository::getUserChats,
            target = _chats,
            onError = { throwable ->
                _errorMessage.value = "Chats konnten nicht geladen werden"
            }
        )
    }

}