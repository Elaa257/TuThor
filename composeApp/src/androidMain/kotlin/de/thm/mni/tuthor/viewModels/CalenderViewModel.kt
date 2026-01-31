package de.thm.mni.tuthor.viewModels

import androidx.lifecycle.viewModelScope
import de.thm.mni.tuthor.dto.SessionCreateDTO
import de.thm.mni.tuthor.dto.SessionsByDate
import de.thm.mni.tuthor.repos.UserRepositoryImpl
import de.thm.mni.tuthor.repositories.SessionRepository
import de.thm.mni.tuthor.types.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CalendarViewModel(
    private val userRepository: UserRepositoryImpl,
    private val sessionRepository: SessionRepository
) : BaseViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user

    private val _sessionsByDate = MutableStateFlow<SessionsByDate>(emptyMap())
    val sessionsByDate: StateFlow<SessionsByDate> = _sessionsByDate

    private val _selectedDateForNewSession = MutableStateFlow<String?>(null)

    private val _newSessionStartHour = MutableStateFlow<Int?>(null)

    private val _newSessionStartMinute = MutableStateFlow<Int?>(null)

    private val _newSessionEndHour = MutableStateFlow<Int?>(null)

    private val _newSessionEndMinute = MutableStateFlow<Int?>(null)

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadItem(
            loader = { userRepository.getCurrentUser() },
            target = _user,
            onError = { throwable ->
                _errorMessage.value = "Termine konnten nicht geladen werden"
            }
        )

        loadSessions()
    }

    fun loadSessions() {
        viewModelScope.launch {
            try {
                _sessionsByDate.value = sessionRepository.loadSessions()
            } catch (_: Exception) {
                _errorMessage.value = "Termine konnten nicht geladen werden"
            }
        }
    }

    fun startAddingSession(date: String? = null) {
        _selectedDateForNewSession.value = date
    }

    fun saveDateForNewSession(date: String) {
        _selectedDateForNewSession.value = date
    }

    fun saveStartTime(hour: Int, minute: Int) {
        _newSessionStartHour.value = hour
        _newSessionStartMinute.value = minute
    }

    fun saveEndTime(hour: Int, minute: Int) {
        _newSessionEndHour.value = hour
        _newSessionEndMinute.value = minute
    }

    fun cancelAddingSession() {
        _selectedDateForNewSession.value = null
        _newSessionStartHour.value = null
        _newSessionStartMinute.value = null
        _newSessionEndHour.value = null
        _newSessionEndMinute.value = null
    }

    fun addTimeSlotToExistingDate(date: String) {
        startAddingSession(date)
    }

    fun deleteTimeSlot(sessionId: Int, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            showLoading()
            try {
                _user.value?.let { user ->

                    sessionRepository.deleteSession(sessionId)

                    loadItems(
                        loader = sessionRepository::loadSessions, _sessionsByDate
                    )

                    cancelAddingSession()
                    onSuccess?.invoke()
                }
            } catch (_: Exception) {
                _errorMessage.value = "Zeitslot konnte nicht gelöscht werden"
            } finally {
                hideLoading()
            }
        }
    }

    fun saveNewSession(onSuccess: (() -> Unit)? = null) {
        val date = _selectedDateForNewSession.value ?: return
        val startHour = _newSessionStartHour.value ?: return
        val startMinute = _newSessionStartMinute.value ?: return
        val endHour = _newSessionEndHour.value ?: return
        val endMinute = _newSessionEndMinute.value ?: return

        val start = "%02d:%02d".format(startHour, startMinute)
        val end = "%02d:%02d".format(endHour, endMinute)

        viewModelScope.launch {
            showLoading()
            try {
                _user.value?.let { user ->
                    val newSession = SessionCreateDTO(
                        providerId = user.id,
                        date = date,
                        start = start,
                        end = end,
                        series = false,
                        userId = null
                    )

                    sessionRepository.createSession(newSession)

                    loadSessions()

                    cancelAddingSession()
                    onSuccess?.invoke()
                }
            } catch (_: Exception) {
                _errorMessage.value = "Termin konnte nicht gespeichert werden"
            } finally {
                hideLoading()
            }
        }


    }
}
