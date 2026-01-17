package de.thm.mni.tuthor.viewModels

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import de.thm.mni.tuthor.types.Module
import de.thm.mni.tuthor.types.TuThorFilter
import de.thm.mni.tuthor.types.University

class FilterViewModel : ViewModel() {

    private val _filterState = mutableStateOf(TuThorFilter())

    private val _workingFilter = mutableStateOf<TuThorFilter?>(null)
    val workingFilter: State<TuThorFilter?> = _workingFilter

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

    fun updateFieldsOfStudy(selected: Set<String>) {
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
