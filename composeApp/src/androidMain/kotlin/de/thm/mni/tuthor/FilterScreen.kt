package de.thm.mni.tuthor

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.thm.mni.tuthor.components.SelectionItem
import de.thm.mni.tuthor.components.HourlyRateSlider
import de.thm.mni.tuthor.components.TuThorButton
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.components.TuThorTopBar
import de.thm.mni.tuthor.types.SelectionType
import de.thm.mni.tuthor.util.toIdLabelMap
import de.thm.mni.tuthor.viewModels.FilterViewModel
import de.thm.mni.tuthor.viewModels.SelectionViewModel
import org.koin.compose.koinInject


@Composable
fun FilterScreen (
    navController: NavController,
    selectionViewModel: SelectionViewModel = koinInject(),
    viewModel: FilterViewModel = koinInject()
) {

    LaunchedEffect(Unit) {
        if (viewModel.workingFilter.value == null) {
            viewModel.startEditing()
        }
    }

    val filter = viewModel.workingFilter.value ?: return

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
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Zurück",
                    modifier = Modifier
                        .size(30.dp)
                        .clickable {
                            navController.navigate("search")
                            shouldDiscardWorkingFilter = true
                        }
                )
            },
            button = {
                Box (
                    modifier = Modifier
                        .clickable { viewModel.reset() }
                ){
                    TuThorText(text = "Zurücksetzen",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            subScreen = true
        )
        LazyColumn(
            modifier = Modifier.weight(1f).padding(horizontal = 20.dp)
        ) {
            item {
                SelectionItem (
                    navController = navController,
                    name = "Hochschule",
                    selectedIds = filter.universities,
                    idToLabel = selectionViewModel.universities.value.toIdLabelMap(),
                    selectionType = SelectionType.UNIVERSITY
                )
            }
            item {
                HorizontalDivider(
                    thickness = 2.dp,
                    color = MaterialTheme.colorScheme.tertiaryContainer
                )
            }
            item {
                SelectionItem (
                    navController = navController,
                    name = "Studiengang",
                    selectedIds = filter.fieldsOfStudy,
                    idToLabel = selectionViewModel.fieldsOfStudy.value.toIdLabelMap(),
                    selectionType = SelectionType.FIELDOFSTUDY
                )
            }
            item {
                HorizontalDivider(
                    thickness = 2.dp,
                    color = MaterialTheme.colorScheme.tertiaryContainer
                )
            }
            item {
                /*TODO: only gets modules*/
                SelectionItem (
                    navController = navController,
                    name = "Allgemeine Skills / Module",
                    selectedIds = filter.modules,
                    selectionType = SelectionType.MODULE,
                    idToLabel = selectionViewModel.modules.value.toIdLabelMap(),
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
                    value = filter.hourlyRate.toFloat(),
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
            TuThorButton (
                text = "Ergebnisse anzeigen",
                backgroundColor = MaterialTheme.colorScheme.primary,
                textStyle = MaterialTheme.typography.bodyLarge,
                height = 35.dp,
                onClick = {/*TODO: implement filtered search*/
                    viewModel.applyWorkingFilter()
                    navController.navigate("search")
                }
            )
        }
    }
}