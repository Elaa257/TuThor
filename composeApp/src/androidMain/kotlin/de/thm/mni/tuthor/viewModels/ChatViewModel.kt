package de.thm.mni.tuthor.viewModels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import de.thm.mni.tuthor.api.ChatSocketManager
import de.thm.mni.tuthor.repos.UserRepositoryImpl
import de.thm.mni.tuthor.repositories.ChatRepo
import de.thm.mni.tuthor.dto.ChatFullViewResponseDTO
import de.thm.mni.tuthor.dto.Message
import de.thm.mni.tuthor.repositories.SessionRepository
import de.thm.mni.tuthor.types.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ChatViewModel(
    savedStateHandle: SavedStateHandle,
    private val chatRepository: ChatRepo,
    private val userRepository: UserRepositoryImpl,
    private val sessionRepository: SessionRepository
) : BaseViewModel() {

    private val chatId: Int = checkNotNull(
        savedStateHandle["chatId"]
    )

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user

    private val _chat = MutableStateFlow<ChatFullViewResponseDTO?>( null)
    val chat: StateFlow<ChatFullViewResponseDTO?> = _chat

    private val _messages = MutableStateFlow<List<Message>> (emptyList())

    val messages: StateFlow<List<Message>> = _messages

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val socketManager = ChatSocketManager()

    init {
        loadItem(
            loader = { userRepository.getCurrentUser() },
            target = _user,
            onError = { throwable ->
                _errorMessage.value = "Chat konnte nicht geladen werden"
            }
        )

        loadItem(
            loader = { chatRepository.getChat(chatId) },
            target = _chat,
            onError = { throwable ->
                _errorMessage.value = "Chat konnte nicht geladen werden"
            }
        )

        loadMessages()
    }

    fun loadMessages() {
        _errorMessage.value = null
        viewModelScope.launch {
            showLoading()
            try {
                val result = chatRepository.getMessages(chatId)
                _messages.value = emptyList()
                _messages.value = result
            } catch (_: Exception) {
                _errorMessage.value = "Nachrichten konnten nicht geladen werden"
            } finally {
                hideLoading()
            }
        }
    }

    fun sendMessage(text: String) {
        viewModelScope.launch {
            socketManager.sendMessage(text)
        }
    }


    fun connectSocket() {
        viewModelScope.launch {
            socketManager.connect(chatId)
            socketManager.listen(this) { message ->
                _messages.value = _messages.value + message
            }
        }
    }

    fun disconnectSocket() {
        viewModelScope.launch {
            socketManager.disconnect()
        }
    }

    fun updateRequest(sessionId: Int?, bookingUserId: Int, sessionRequestId: Int?, accepted: Boolean) {
        _errorMessage.value = null
        if(sessionId == null || sessionRequestId == null) {
            _errorMessage.value = if(accepted) "Anfrage konnte nicht bestätigt werden" else "Anfrage konnte nicht abgelehnt werden"
            return
        }
        viewModelScope.launch {
            showLoading()
            try {
                sessionRepository.updateSession(
                    sessionId = sessionId,
                    bookingUserId = bookingUserId,
                    sessionRequestId = sessionRequestId,
                    accepted = accepted
                )
                loadMessages()
            } catch (_: Exception) {
                _errorMessage.value = if(accepted) "Anfrage konnte nicht bestätigt werden" else "Anfrage konnte nicht abgelehnt werden"
            } finally {
                hideLoading()
            }
        }
    }
}