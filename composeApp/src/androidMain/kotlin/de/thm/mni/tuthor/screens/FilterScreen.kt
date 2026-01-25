package de.thm.mni.tuthor.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import de.thm.mni.tuthor.components.FilterItem
import de.thm.mni.tuthor.components.HourlyRateSlider
import de.thm.mni.tuthor.components.TuThorButton
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.components.TuThorTopBar
import de.thm.mni.tuthor.types.SelectionType
import de.thm.mni.tuthor.viewModels.FilterViewModel
import de.thm.mni.tuthor.viewModels.SearchViewModel
import org.koin.compose.koinInject


@Composable
fun FilterScreen (
    onBack: () -> Unit,
    onItemClick: (SelectionType) -> Unit,
    viewModel: FilterViewModel = koinInject(),
    searchViewModel: SearchViewModel = koinInject()
) {
    val loadedFilter = viewModel.workingFilter.collectAsState().value
    val errorMessage by viewModel.errorMessage.collectAsState()

    LaunchedEffect(loadedFilter) {
        if (loadedFilter == null) {
            viewModel.startEditing()
        }
    }

    var shouldDiscardWorkingFilter by remember { mutableStateOf(false) }

    // removes working filters asynchron to prevent rerendering
    LaunchedEffect(shouldDiscardWorkingFilter) {
        if (shouldDiscardWorkingFilter) {
            viewModel.discardWorkingFilter()
            shouldDiscardWorkingFilter = false
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        TuThorTopBar(
            text = "Filter",
            onIconClick = {
                onBack()
                shouldDiscardWorkingFilter = true
            },
            button = {
                Box (
                    modifier = Modifier
                        .clickable {
                            viewModel.reset()
                            searchViewModel.clearFilter()
                        }
                ){
                    TuThorText(text = "Zurücksetzen",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            subScreen = true
        )
        loadedFilter?.let { filter ->
            LazyColumn(
                modifier = Modifier.weight(1f).padding(horizontal = 20.dp)
            ) {
                item {
                    FilterItem (
                        onClick = {onItemClick(SelectionType.UNIVERSITY)},
                        name = "Hochschule",
                        selectedOptions = filter.universities,
                        filterType = SelectionType.UNIVERSITY
                    )
                }
                item {
                    HorizontalDivider(
                        thickness = 2.dp,
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    )
                }
                item {
                    FilterItem (
                        onClick = {onItemClick(SelectionType.FIELDOFSTUDY)},
                        name = "Studiengang",
                        selectedOptions = filter.fieldsOfStudy,
                        filterType = SelectionType.FIELDOFSTUDY
                    )
                }
                item {
                    HorizontalDivider(
                        thickness = 2.dp,
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    )
                }
                item {
                    FilterItem (
                        onClick = {onItemClick(SelectionType.SKILL)},
                        name = "Allgemeine Skills",
                        selectedOptions = filter.skills,
                        filterType = SelectionType.SKILL,
                        chipColor = MaterialTheme.colorScheme.tertiary
                    )
                }
                item {
                    HorizontalDivider(
                        thickness = 2.dp,
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    )
                }
                item {
                    FilterItem (
                        onClick = {onItemClick(SelectionType.MODULE)},
                        name = "Fachbezogene Module",
                        selectedOptions = filter.modules,
                        filterType = SelectionType.MODULE,
                        chipColor = MaterialTheme.colorScheme.tertiary
                    )
                }
                item {
                    HorizontalDivider(
                        thickness = 2.dp,
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    )
                }
                item {
                    HourlyRateSlider(
                        value = filter.hourlyRate?.toFloat() ?: 5f,
                        onRateChanged = { viewModel.updateHourlyRate(it.toInt()) }
                    )
                }
            }

            HorizontalDivider(
                thickness = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, start = 12.dp, end = 12.dp, bottom = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                errorMessage?.let {
                    TuThorText(modifier = Modifier.fillMaxWidth(), text = it, textColor = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center )
                    Spacer(Modifier.height(10.dp))
                }

                TuThorButton (
                    text = "Ergebnisse anzeigen",
                    backgroundColor = MaterialTheme.colorScheme.primary,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    height = 35.dp,
                    onClick = {
                        viewModel.getFilteredUsers(
                            onApply = { appliedFilter ->
                            searchViewModel.setFilter(appliedFilter) },
                            onSuccess = onBack
                        )
                    }
                )
            }
        }
    }
}