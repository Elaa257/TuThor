package de.thm.mni.tuthor.viewModels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import de.thm.mni.tuthor.repos.UserRepositoryImpl
import de.thm.mni.tuthor.repositories.FieldOfStudyRepo
import de.thm.mni.tuthor.repositories.ImageUploadRepo
import de.thm.mni.tuthor.repositories.SessionRepository
import de.thm.mni.tuthor.repositories.UniversityRepository
import de.thm.mni.tuthor.types.FieldOfStudy
import de.thm.mni.tuthor.types.Module
import de.thm.mni.tuthor.types.Skill
import de.thm.mni.tuthor.types.University
import de.thm.mni.tuthor.types.User
import de.thm.mni.tuthor.util.toggleItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val uniRepo: UniversityRepository,
    private val fieldOfStudyRepo: FieldOfStudyRepo,
    private val userRepository: UserRepositoryImpl,
    private val sessionRepository: SessionRepository,
    private val imageUploadRepo: ImageUploadRepo
) : BaseViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user

    private val _workingUser = MutableStateFlow<User?>(null)
    val workingUser: StateFlow<User?> = _workingUser

    private val _universities = MutableStateFlow<List<University>>(emptyList())
    val universities: StateFlow<List<University>> = _universities

    private val _fieldsOfStudy = MutableStateFlow<List<FieldOfStudy>>(emptyList())
    val fieldsOfStudy: StateFlow<List<FieldOfStudy>> = _fieldsOfStudy

    var payPerHourInput by mutableStateOf<String?>(null)
        private set

    private val _updatedProfileImage = MutableStateFlow<Boolean>(false)
    val updatedProfileImage: StateFlow<Boolean> = _updatedProfileImage

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    init {
        loadItem(
            loader = { userRepository.getCurrentUser() },
            target = _user,
            onError = { throwable ->
                _errorMessage.value = "Profil konnte nicht geladen werden"
            }
        )

        loadItems(uniRepo::getAllUniversities, _universities)
        loadItems(fieldOfStudyRepo::getAllFieldsOfStudy, _fieldsOfStudy)
    }

    fun loadProfile() {
        viewModelScope.launch {
            try {
                clear()
                _user.value = userRepository.getCurrentUser()
            } catch (_: Exception) {
                _errorMessage.value = "Profil konnte nicht geladen werden"
            }
        }
    }

    fun clear() {
        _user.value = null
        _errorMessage.value = null
    }

    fun startEditing() {
        _user.value?.let { user ->
            _workingUser.value  = user.copy(
                commonSkills = user.commonSkills.toList(),
                modules = user.modules.toList()
            )
        }
    }

    private fun clearError() {
        _errorMessage.value = null
    }

    fun discardChanges() {
        clearError()
        _workingUser.value = null
        payPerHourInput = null
        _updatedProfileImage.value = false
    }

    fun onPayPerHourChange(input: String) {
        clearError()
        if (input.isBlank()) {
            payPerHourInput = null
            _workingUser.value?.let {
                _workingUser.value = it.copy(payPerHour = null)
            }
            return
        }
        if (input.all { it.isDigit() }) {
            payPerHourInput = input
            _workingUser.value?.let {
                _workingUser.value = it.copy(payPerHour = input.toInt())
            }
        }
    }

    fun updateName(newName: String) {
        _workingUser.value?.let {
            _workingUser.value = it.copy(name = newName)
            clearError()
        }
    }

    fun updateFieldOfStudy(newField: FieldOfStudy) {
        _workingUser.value?.let {
            _workingUser.value = it.copy(fieldOfStudy = newField)
            clearError()
        }
    }

    fun updateUniversity(newUniversity: University) {
        _workingUser.value?.let {
            _workingUser.value = it.copy(university = newUniversity)
            clearError()
        }
    }

    fun updateProfileImage(newImageUrl: String?) {
        _updatedProfileImage.value = true
        _workingUser.value?.let {
            _workingUser.value = it.copy(profileImageUrl = newImageUrl)
        }
    }

    fun toggleSkill(skill: Skill) {
        val current = _workingUser.value?.commonSkills ?: emptyList()

        val updated = toggleItem(current, skill)

        _workingUser.value = _workingUser.value?.copy(commonSkills = updated)
    }

    fun toggleModule(module: Module) {
        val current = _workingUser.value?.modules ?: emptyList()

        val updated = toggleItem(current, module)

        _workingUser.value = _workingUser.value?.copy(modules = updated)
    }

    fun getFirstEmptyField(): String? {
        val current = _workingUser.value ?: return null

        val fields = listOf(
            "Name" to current.name,
            "Studiengang" to current.fieldOfStudy.name,
            "Bildungseinrichtung" to current.university.name
        )

        return fields.firstOrNull { it.second.isBlank() }?.first
    }

    fun removeTuThor(onSuccess: (() -> Unit)? = null) {
        clearError()
        viewModelScope.launch {
            showLoading()
            _errorMessage.value = null
            try {
                _workingUser.value?.let { user ->
                    val updatedUser = user.copy(
                        commonSkills = emptyList(),
                        modules = emptyList(),
                        payPerHour = null
                    )
                    _user.value = userRepository.updateUser(updatedUser, null)
                }

                sessionRepository.deleteSessionsForCurrentUser()

                _workingUser.value = null
                payPerHourInput = null
                _updatedProfileImage.value = false

                onSuccess?.invoke()
            } catch (_: Exception) {
                _errorMessage.value = "TuThor-Angaben konnten nicht vollständig gelöscht werden"
            } finally {
                hideLoading()
            }
        }
    }

    fun saveProfile(onSuccess: (() -> Unit)? = null) {
        clearError()

        val emptyField = getFirstEmptyField()
        if (emptyField != null) {
            _errorMessage.value = "$emptyField darf nicht leer sein"
            return
        }

        viewModelScope.launch {
            showLoading()
            _errorMessage.value = null
            try {
                _workingUser.value?.let { user ->
                    val updatedUser = user.copy(
                        payPerHour = if(payPerHourInput == null) null else user.payPerHour
                    )

                    var hasImage: Boolean? = null


                    if(_updatedProfileImage.value && user.profileImageUrl != null) {
                        user.profileImageUrl.let { image ->
                            imageUploadRepo.uploadImage(image!!)

                            hasImage = true
                        }
                    }
                    if(_updatedProfileImage.value && user.profileImageUrl == null) {
                        hasImage = false
                    }

                    val newUser = userRepository.updateUser(updatedUser, hasImage)

                    _user.value = newUser
                }

                _workingUser.value = null
                payPerHourInput = null
                _updatedProfileImage.value = false

                onSuccess?.invoke()
            } catch (_: Exception) {
                _errorMessage.value = "Änderungen konnten nicht gespeichert werden"
            } finally {
                hideLoading()
            }
        }
    }
}