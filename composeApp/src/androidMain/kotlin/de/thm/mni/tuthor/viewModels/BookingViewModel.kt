package de.thm.mni.tuthor.viewModels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import de.thm.mni.tuthor.repos.UserRepositoryImpl
import de.thm.mni.tuthor.repositories.SessionRepository
import de.thm.mni.tuthor.types.Session
import de.thm.mni.tuthor.types.SessionsByDate
import de.thm.mni.tuthor.types.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BookingViewModel(
    private val userRepository: UserRepositoryImpl,
    private val sessionRepository: SessionRepository,
    savedStateHandle: SavedStateHandle
): BaseViewModel() {


    private val userId: Int = checkNotNull(
        savedStateHandle["userId"]
    )

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user

    private val _sessionsByDate = MutableStateFlow<SessionsByDate>(emptyMap())
    val sessionsByDate: StateFlow<SessionsByDate> = _sessionsByDate

    private val _selectedSlot = MutableStateFlow<Int?>(null)
    val selectedSlot: StateFlow<Int?> = _selectedSlot

    private val _selectedDateIndex = MutableStateFlow(0)
    val selectedDateIndex: StateFlow<Int> = _selectedDateIndex

    private val _selectedSessions = MutableStateFlow<List<Session>>(emptyList())
    val selectedSessions: StateFlow<List<Session>> = _selectedSessions

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    init {
        loadItem(
            loader = { userRepository.getUser(userId) },
            target = _user,
            onError = { throwable ->
                _errorMessage.value = "Termine konnten nicht geladen werden"
            }
        )

        loadItems(
            loader = {sessionRepository.getFreeSessions(1)}, _sessionsByDate,
            onError = { throwable ->
                _errorMessage.value = "Termine konnten nicht geladen werden"
            }
        )

        viewModelScope.launch {
            showLoading()
            try {
                _sessionsByDate.collect { map ->
                    _selectedSessions.value = map.values.firstOrNull().orEmpty()
                }
            } catch (_: Exception) {
                _errorMessage.value = "Termine konnten nicht geladen werden"
            } finally {
                hideLoading()
            }
        }
    }

    fun toggleSelectedSlot(index: Int?) {
        _selectedSlot.value = index
    }

    fun changeSelectedDate(index: Int, sessions: List<Session>) {
        _selectedDateIndex.value = index
        _selectedSessions.value = sessions
    }
}
