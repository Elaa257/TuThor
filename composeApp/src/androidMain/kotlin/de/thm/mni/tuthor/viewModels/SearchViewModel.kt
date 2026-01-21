package de.thm.mni.tuthor.viewModels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.viewModelScope
import androidx.paging.LoadState
import androidx.paging.cachedIn
import androidx.paging.compose.LazyPagingItems
import de.thm.mni.tuthor.repos.UserRepositoryImpl
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

class SearchViewModel(
    private val repository: UserRepositoryImpl
) : BaseViewModel() {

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

    fun observeLoadState(pagingItems: LazyPagingItems<*>) {
        viewModelScope.launch {
            snapshotFlow { pagingItems.loadState }
                .collect { loadState ->
                    setLoadingState(loadState.refresh is LoadState.Loading)
                }
        }
    }
}
