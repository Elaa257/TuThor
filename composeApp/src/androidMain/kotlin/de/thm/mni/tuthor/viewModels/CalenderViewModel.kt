package de.thm.mni.tuthor.viewModels

import de.thm.mni.tuthor.repos.UserRepositoryImpl
import de.thm.mni.tuthor.repositories.SessionRepository
import de.thm.mni.tuthor.types.SessionsByDate
import de.thm.mni.tuthor.types.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CalendarViewModel(
    private val userRepository: UserRepositoryImpl,
    private val sessionRepository: SessionRepository
) : BaseViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user

    private val _sessionsByDate = MutableStateFlow<SessionsByDate>(emptyMap())
    val sessionsByDate: StateFlow<SessionsByDate> = _sessionsByDate

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadItem(
            loader = { userRepository.getCurrentUser() },
            target = _user,
            onError = { throwable ->
                _errorMessage.value = "User konnte nicht geladen werden"
            }
        )

        loadItems(
            loader = sessionRepository::loadSessions, _sessionsByDate
        )
    }

    /*fun toggleSession(session: Session) {
        val current = _workingUser.value?.sessions ?: emptyList()

        var updated: List<Session>

        if (current.any { it.id == session.id }) {
            updated = current.filterNot { it.id == session.id }
        } else {
            updated = current + session
        }

        _workingUser.value = _workingUser.value?.copy(sessions = updated)
    }*/
}
