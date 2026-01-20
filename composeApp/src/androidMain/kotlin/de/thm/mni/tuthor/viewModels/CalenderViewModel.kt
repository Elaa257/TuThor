package de.thm.mni.tuthor.viewModels

import androidx.lifecycle.viewModelScope
import de.thm.mni.tuthor.dto.CreateSessionDTO
import de.thm.mni.tuthor.repos.UserRepositoryImpl
import de.thm.mni.tuthor.repositories.SessionRepository
import de.thm.mni.tuthor.types.SessionsByDate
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
                _errorMessage.value = "User konnte nicht geladen werden"
            }
        )

        loadItems(
            loader = sessionRepository::loadSessions, _sessionsByDate
        )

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

    fun deleteAllSessionsForDate(date: String, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            try {
                _user.value?.let { user ->

                    sessionRepository.deleteSessionsForDate(date)

                    loadItems(
                        loader = sessionRepository::loadSessions, _sessionsByDate
                    )

                    cancelAddingSession()
                    onSuccess?.invoke()
                }
            } catch (e: Exception) {
                _errorMessage.value = "Fehler beim Löschen: ${e.message}"
            }
        }
    }

    fun deleteTimeSlot(sessionId: Int, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            try {
                _user.value?.let { user ->

                    sessionRepository.deleteSession(sessionId)

                    loadItems(
                        loader = sessionRepository::loadSessions, _sessionsByDate
                    )

                    cancelAddingSession()
                    onSuccess?.invoke()
                }
            } catch (e: Exception) {
                _errorMessage.value = "Fehler beim Löschen: ${e.message}"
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
            try {
                _user.value?.let { user ->
                    val newSession = CreateSessionDTO(
                        providerId = user.id,
                        date = date,
                        start = start,
                        end = end,
                        free = true,
                        series = false /*TODO: add series*/
                    )

                    sessionRepository.createSession(newSession)

                    loadItems(
                        loader = sessionRepository::loadSessions, _sessionsByDate
                    )

                    cancelAddingSession()
                    onSuccess?.invoke()
                }
            } catch (e: Exception) {
                _errorMessage.value = "Fehler beim Speichern: ${e.message}"
            }
        }


    }
}
