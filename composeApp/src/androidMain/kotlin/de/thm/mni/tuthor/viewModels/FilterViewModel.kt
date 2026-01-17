package de.thm.mni.tuthor.viewModels

import androidx.lifecycle.ViewModel
import de.thm.mni.tuthor.types.FieldOfStudy
import de.thm.mni.tuthor.types.Module
import de.thm.mni.tuthor.types.TuThorFilter
import de.thm.mni.tuthor.types.University
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FilterViewModel : ViewModel() {

    private val _filterState = MutableStateFlow(TuThorFilter())

    private val _workingFilter = MutableStateFlow<TuThorFilter?>(null)
    val workingFilter: StateFlow<TuThorFilter?> = _workingFilter

    fun startEditing() {
        _workingFilter.value  = _filterState.value.copy()
    }

    fun applyWorkingFilter() {
        _workingFilter.value?.let {
            _filterState.value = it
        }
        _workingFilter.value = null
    }

    fun discardWorkingFilter() {
        _workingFilter.value = null
    }

    fun updateUniversities(selected: List<University>) {
        _workingFilter.value = _workingFilter.value?.copy(universities = selected)
    }

    fun updateModules(selected: List<Module>) {
        _workingFilter.value = _workingFilter.value?.copy(modules = selected)
    }

    fun updateFieldsOfStudy(selected: List<FieldOfStudy>) {
        _workingFilter.value = _workingFilter.value?.copy(fieldsOfStudy = selected)
    }

    fun updateHourlyRate(rate: Int) {
        _workingFilter.value = _workingFilter.value?.copy(hourlyRate = rate)
    }

    fun reset() {
        _workingFilter.value = TuThorFilter()
        _filterState.value = TuThorFilter()
    }
}
