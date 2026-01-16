package de.thm.mni.tuthor.viewModels

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.viewModelScope
import de.thm.mni.tuthor.repositories.FieldOfStudyRepo
import de.thm.mni.tuthor.repositories.UniversityRepository
import de.thm.mni.tuthor.types.FieldOfStudy
import de.thm.mni.tuthor.types.University
import de.thm.mni.tuthor.types.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val uniRepo: UniversityRepository,
    private val fieldOfStudyRepo: FieldOfStudyRepo
) : BaseViewModel() {

    private val _universities = mutableStateOf<List<University>>(emptyList())
    val universities: State<List<University>> = _universities

    private val _fieldsOfStudy = mutableStateOf<List<FieldOfStudy>>(emptyList())
    val fieldsOfStudy: State<List<FieldOfStudy>> = _fieldsOfStudy

    init {
        loadItems(uniRepo::getAllUniversities, _universities)
        loadItems(fieldOfStudyRepo::getAllFieldsOfStudy, _fieldsOfStudy)
    }

    private val _user = MutableStateFlow(User(1)) // TODO: get current user
    val user: StateFlow<User> = _user.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun updateName(newName: String) {
        _user.value = _user.value.copy(name = newName)
    }

    fun updateFieldOfStudy(newField: String) {
        _user.value = _user.value.copy(fieldOfStudy = newField)
    }

    fun updateUniversity(newUniversity: String) {
        _user.value = _user.value.copy(university = newUniversity)
    }

    fun updateProfileImage(newImageUrl: String) {
        _user.value = _user.value.copy(profileImageUrl = newImageUrl)
    }

    fun addCommonSkill(skill: String) {
        val updatedSkills = _user.value.commonSkills.toMutableList()
        if (!updatedSkills.contains(skill)) {
            updatedSkills.add(skill)
            _user.value = _user.value.copy(commonSkills = updatedSkills)
        }
    }

    fun removeCommonSkill(skill: String) {
        val updatedSkills = _user.value.commonSkills.toMutableList()
        updatedSkills.remove(skill)
        _user.value = _user.value.copy(commonSkills = updatedSkills)
    }

    fun addModule(module: String) {
        val updatedModules = _user.value.modules.toMutableList()
        if (!updatedModules.contains(module)) {
            updatedModules.add(module)
            _user.value = _user.value.copy(modules = updatedModules)
        }
    }

    fun removeModule(module: String) {
        val updatedModules = _user.value.modules.toMutableList()
        updatedModules.remove(module)
        _user.value = _user.value.copy(modules = updatedModules)
    }

    fun saveProfile(onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                // TODO: Connect Backend
                kotlinx.coroutines.delay(1000) // Simuliert Netzwerk-Latenz

                onSuccess?.invoke()
            } catch (e: Exception) {
                _errorMessage.value = "Fehler beim Speichern: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}