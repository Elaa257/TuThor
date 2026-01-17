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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.thm.mni.tuthor.components.FilterItem
import de.thm.mni.tuthor.components.HourlyRateSlider
import de.thm.mni.tuthor.components.TuThorButton
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.components.TuThorTopBar
import de.thm.mni.tuthor.types.SelectionType
import de.thm.mni.tuthor.viewModels.FilterViewModel
import org.koin.compose.koinInject


@Composable
fun FilterScreen (
    navController: NavController,
    viewModel: FilterViewModel = koinInject()
) {
    var filter = viewModel.workingFilter.collectAsState().value

    LaunchedEffect(Unit) {
        if (filter == null) {
            viewModel.startEditing()
        }
    }

    //val filter = viewModel.workingFilter.collectAsState().value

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
        if (filter == null) {
            return
        }
        LazyColumn(
            modifier = Modifier.weight(1f).padding(horizontal = 20.dp)
        ) {
            item {
                FilterItem (
                    navController = navController,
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
                    navController = navController,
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
                /*TODO: only gets modules*/
                FilterItem (
                    navController = navController,
                    name = "Allgemeine Skills / Module",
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