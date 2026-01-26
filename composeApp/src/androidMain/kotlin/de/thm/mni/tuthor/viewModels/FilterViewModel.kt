package de.thm.mni.tuthor.viewModels

import androidx.lifecycle.viewModelScope
import de.thm.mni.tuthor.types.FieldOfStudy
import de.thm.mni.tuthor.types.Module
import de.thm.mni.tuthor.types.Skill
import de.thm.mni.tuthor.types.TuThorFilter
import de.thm.mni.tuthor.types.University
import de.thm.mni.tuthor.util.toggleItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FilterViewModel : BaseViewModel() {

    private val _filterState = MutableStateFlow(TuThorFilter())

    private val _workingFilter = MutableStateFlow<TuThorFilter?>(null)
    val workingFilter: StateFlow<TuThorFilter?> = _workingFilter

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun startEditing() {
        _workingFilter.value  = _filterState.value.copy()
    }

    fun applyWorkingFilter(onApply: ((TuThorFilter) -> Unit)? = null) {
        _workingFilter.value?.let {
            _filterState.value = it
            onApply?.invoke(it)
        }
        _workingFilter.value = null
    }

    fun discardWorkingFilter() {
        _workingFilter.value = null
    }

    fun setSubjectFilter(subject: Module) {
        _workingFilter.value = _filterState.value.copy(
            modules = listOf(subject)
        )
    }

    fun toggleUniversity(university: University) {
        val current = _workingFilter.value?.universities ?: emptyList()

        val updated = toggleItem(current, university)

        _workingFilter.value =
            _workingFilter.value?.copy(universities = updated)
    }

    fun toggleSkill(skill: Skill) {
        val current = _workingFilter.value?.skills ?: emptyList()

        val updated = toggleItem(current, skill)

        _workingFilter.value =
            _workingFilter.value?.copy(skills = updated)
    }

    fun toggleModule(module: Module) {
        val current = _workingFilter.value?.modules ?: emptyList()

        val updated = toggleItem(current, module)

        _workingFilter.value =
            _workingFilter.value?.copy(modules = updated)
    }

    fun toggleFieldOfStudy(field: FieldOfStudy) {
        val current = _workingFilter.value?.fieldsOfStudy ?: emptyList()

        val updated = toggleItem(current, field)

        _workingFilter.value =
            _workingFilter.value?.copy(fieldsOfStudy = updated)
    }

    fun updateHourlyRate(rate: Int) {
        _workingFilter.value = _workingFilter.value?.copy(hourlyRate = rate)
    }

    fun reset() {
        _workingFilter.value = TuThorFilter()
        _filterState.value = TuThorFilter()
    }

    fun getFilteredUsers(onApply: (TuThorFilter) -> Unit, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            showLoading()
            try {
                applyWorkingFilter(onApply)

                onSuccess?.invoke()
            } catch (_: Exception) {
                _errorMessage.value = "Filter konnten nicht angewendet werden"
            } finally {
                hideLoading()
            }
        }
    }
}
