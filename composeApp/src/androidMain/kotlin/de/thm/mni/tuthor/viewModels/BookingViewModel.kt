package de.thm.mni.tuthor.viewModels

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import de.thm.mni.tuthor.dto.SelectedSession
import de.thm.mni.tuthor.dto.SessionResponseDTO
import de.thm.mni.tuthor.dto.SessionsByDate
import de.thm.mni.tuthor.repos.UserRepositoryImpl
import de.thm.mni.tuthor.repositories.ChatRepo
import de.thm.mni.tuthor.repositories.SessionRepository
import de.thm.mni.tuthor.types.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BookingViewModel(
    private val userRepository: UserRepositoryImpl,
    private val sessionRepository: SessionRepository,
    private val chatRepository: ChatRepo,
    savedStateHandle: SavedStateHandle
): BaseViewModel() {

    private val userId: Int = checkNotNull(
        savedStateHandle["userId"]
    )

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    private val _sessionsByDate = MutableStateFlow<SessionsByDate>(emptyMap())
    val sessionsByDate: StateFlow<SessionsByDate> = _sessionsByDate

    private val _selectedDateIndex = MutableStateFlow(0)
    val selectedDateIndex: StateFlow<Int> = _selectedDateIndex

    private val _selectedSessions = MutableStateFlow<List<SessionResponseDTO>>(emptyList())
    val selectedSessions: StateFlow<List<SessionResponseDTO>> = _selectedSessions

    private val _selectedBookingSlot =
        MutableStateFlow<SelectedSession?>(null)

    val selectedBookingSlot: StateFlow<SelectedSession?> =
        _selectedBookingSlot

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
            loader = {userRepository.getFreeSessions(userId)}, _sessionsByDate,
            onError = { throwable ->
                _errorMessage.value = "Termine konnten nicht geladen werden"
            }
        )

        loadItem(
            loader = { userRepository.getCurrentUser() },
            target = _currentUser,
            onError = { throwable ->
                _errorMessage.value = "Profil konnte nicht geladen werden"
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

    fun selectSlot(session: SessionResponseDTO) {
        _selectedBookingSlot.value = SelectedSession (
            providerId = user.value!!.id,
            date = session.date,
            start = session.start,
            end = session.end,
            id = session.id
        )
    }

    fun clearSlotSelection() {
        _selectedBookingSlot.value = null
    }


    fun changeSelectedDate(index: Int, sessions: List<SessionResponseDTO>) {
        _selectedDateIndex.value = index
        _selectedSessions.value = sessions
        clearSlotSelection()
    }

    fun sendBookingRequest(onSuccess: (Int) -> Unit) {
        viewModelScope.launch {
            try {
                val selectedSlot = _selectedBookingSlot.value
                val current = currentUser.value

                if (selectedSlot == null || current == null) {
                    _errorMessage.value = "Slot oder User nicht ausgewählt"
                    return@launch
                }

                val response = sessionRepository.createSessionRequest(
                    selectedSlot.id,
                    current.id
                )

                onSuccess(response.chatId)
            } catch (e: Exception) {
                Log.e("booking", "Error", e)
                _errorMessage.value = "Termin konnte nicht angefragt werden"
            }
        }
    }
}
