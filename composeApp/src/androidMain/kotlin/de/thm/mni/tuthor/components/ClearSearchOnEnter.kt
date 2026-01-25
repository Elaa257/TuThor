package de.thm.mni.tuthor.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import de.thm.mni.tuthor.viewModels.FilterViewModel
import de.thm.mni.tuthor.viewModels.SearchViewModel
import org.koin.compose.koinInject

@Composable
fun ClearSearchOnEnter(
    searchViewModel: SearchViewModel = koinInject(),
    filterViewModel: FilterViewModel = koinInject()
) {
    LaunchedEffect(Unit) {
        searchViewModel.clearQuery()
        searchViewModel.clearFilter()
        filterViewModel.reset()
    }
}
