package de.thm.mni.tuthor.viewModels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import de.thm.mni.tuthor.api.UserRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flatMapLatest

class SearchViewModel(
    private val repository: UserRepository
) : ViewModel() {

    var query by mutableStateOf("")
        private set

    @OptIn(ExperimentalCoroutinesApi::class)
    val users = snapshotFlow { query }
        .flatMapLatest {
            repository.searchUsers(it).flow
        }
        .cachedIn(viewModelScope)

    fun onQueryChange(newQuery: String) {
        query = newQuery
    }

    fun onRouteChanged(preserveQuery: Boolean) {
        if (!preserveQuery) query = ""
    }
}
