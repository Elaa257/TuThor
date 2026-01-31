package de.thm.mni.tuthor.viewModels

import androidx.lifecycle.viewModelScope
import de.thm.mni.tuthor.api.ChatOverviewSocketManager
import de.thm.mni.tuthor.dto.ChatViewResponseDTO
import de.thm.mni.tuthor.repos.UserRepositoryImpl
import de.thm.mni.tuthor.repositories.ChatRepo
import de.thm.mni.tuthor.types.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MessagesOverviewViewModel (
    private val chatRepository: ChatRepo,
    private val userRepository: UserRepositoryImpl
) : BaseViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user

    private val _chats = MutableStateFlow<List<ChatViewResponseDTO>?>(emptyList())

    val chats: StateFlow<List<ChatViewResponseDTO>?> = _chats

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val overviewSocketManager = ChatOverviewSocketManager()

    init {
        loadChats()

        loadItem(
            loader = { userRepository.getCurrentUser() },
            target = _user,
            onError = { throwable ->
                _errorMessage.value = "Chats konnten nicht geladen werden"
            }
        )
    }

    fun startListeningOverview() {
        viewModelScope.launch {
            overviewSocketManager.connect(this) { update ->
                _chats.update { oldChats ->
                    oldChats?.map { chat ->
                        if (chat.chatId == update.chatId) update else chat
                    }
                }
            }
        }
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

    fun disconnectSocket() {
        viewModelScope.launch {
            overviewSocketManager.disconnect()
        }
    }
}