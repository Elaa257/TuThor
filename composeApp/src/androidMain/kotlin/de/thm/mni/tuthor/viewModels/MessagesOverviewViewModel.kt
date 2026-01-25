package de.thm.mni.tuthor.viewModels

import androidx.lifecycle.viewModelScope
import de.thm.mni.tuthor.repositories.ChatRepo
import de.thm.mni.tuthor.types.ChatViewResponseDTO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MessagesOverviewViewModel (
    private val chatRepository: ChatRepo
) : BaseViewModel() {

    private val _chats = MutableStateFlow<List<ChatViewResponseDTO>?>(emptyList())

    val chats: StateFlow<List<ChatViewResponseDTO>?> = _chats

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadChats()
    }

    fun loadChats() {
        _errorMessage.value = null
        viewModelScope.launch {
            showLoading()
            try {
                val result = chatRepository.getUserChats()
                _chats.value = emptyList()
                _chats.value = result
            } catch (_: Exception) {
                _errorMessage.value = "Chats konnten nicht geladen werden"
            } finally {
                hideLoading()
            }
        }
    }
}