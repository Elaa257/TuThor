package de.thm.mni.tuthor.viewModels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import de.thm.mni.tuthor.repos.UserRepositoryImpl
import de.thm.mni.tuthor.repositories.ChatRepo
import de.thm.mni.tuthor.types.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PublicProfileViewModel(
    private val userRepository: UserRepositoryImpl,
    private val chatRepository: ChatRepo,
    savedStateHandle: SavedStateHandle
) : BaseViewModel() {

    private val userId: Int = checkNotNull(
        savedStateHandle["userId"]
    )

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadItem(
            loader = { userRepository.getUser(userId) },
            target = _user,
            onError = {
                _errorMessage.value = "Nutzer konnte nicht geladen werden"
            }
        )

        loadItem(
            loader = { userRepository.getCurrentUser() },
            target = _currentUser,
            onError = { throwable ->
                _errorMessage.value = "Profil konnte nicht geladen werden"
            }
        )
    }

    fun createOrGetChat(otherUserId: Int, onSuccess: (Int) -> Unit) {
        viewModelScope.launch {
            try {
                val chat = chatRepository.createChat(currentUser.value!!.id, otherUserId)
                if(chat != null) {
                    onSuccess(chat.chatId)
                }
            } catch (_: Exception) {
                _errorMessage.value = "Chat konnte nicht erstellt werden"
            }
        }
    }

}