package de.thm.mni.tuthor.viewModels

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import de.thm.mni.tuthor.types.TuThorFilter

class FilterViewModel : ViewModel() {

    private val _filterState = mutableStateOf(TuThorFilter())
    val filterState: State<TuThorFilter> = _filterState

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

    fun updateUniversities(selected: Set<String>) {
        _workingFilter.value = _workingFilter.value?.copy(universities = selected)
    }

    fun updateModules(selected: Set<String>) {
        _workingFilter.value = _workingFilter.value?.copy(modules = selected)
    }

    fun updateFieldsOfStudy(selected: Set<String>) {
        _workingFilter.value = _workingFilter.value?.copy(fieldsOfStudy = selected)
    }

    fun updateHourlyRate(rate: Int) {
        _workingFilter.value = _workingFilter.value?.copy(hourlyRate = rate)
    }

    fun reset() {
        discardWorkingFilter()
        _filterState.value = TuThorFilter()
    }
}
