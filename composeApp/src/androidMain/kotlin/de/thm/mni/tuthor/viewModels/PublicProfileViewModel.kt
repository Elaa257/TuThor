package de.thm.mni.tuthor.viewModels

import de.thm.mni.tuthor.repos.UserRepositoryImpl
import de.thm.mni.tuthor.types.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PublicProfileViewModel(
    private val userRepository: UserRepositoryImpl
) : BaseViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun loadUserById(userId: Int) {
        loadItem(
            loader = { userRepository.getUser(userId) },
            target = _user,
            onError = { throwable ->
                _errorMessage.value = "User konnte nicht geladen werden"
            }
        )
    }
}