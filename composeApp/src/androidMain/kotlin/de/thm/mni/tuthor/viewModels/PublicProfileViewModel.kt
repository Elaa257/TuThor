package de.thm.mni.tuthor.viewModels

import androidx.lifecycle.SavedStateHandle
import de.thm.mni.tuthor.repos.UserRepositoryImpl
import de.thm.mni.tuthor.types.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PublicProfileViewModel(
    private val userRepository: UserRepositoryImpl,
    savedStateHandle: SavedStateHandle
) : BaseViewModel() {

    private val userId: Int = checkNotNull(
        savedStateHandle["userId"]
    )

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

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
    }
}