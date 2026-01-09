package de.thm.mni.tuthor

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.thm.mni.tuthor.components.FilterItem
import de.thm.mni.tuthor.components.HourlyRateSlider
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.components.TuThorTopBar
import de.thm.mni.tuthor.types.FilterType
import de.thm.mni.tuthor.util.getCurrentSelectedOptions


@Composable
fun FilterScreen (navController: NavController) {
    val selectedUniversities = getCurrentSelectedOptions(navController, FilterType.UNIVERSITY)

    val selectedFieldOfStudy = getCurrentSelectedOptions(navController, FilterType.FIELDOFSTUDY)

    val selectedModules = getCurrentSelectedOptions(navController, FilterType.MODULE)

    var hourlyRate by remember { mutableStateOf(30f) }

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
                        .clickable(onClick = { navController.navigate("search") })/*TODO: save filters*/
                )
            },
            button = {
                Box (
                    modifier = Modifier
                        .clickable { /*TODO: add reset*/ }
                ){
                    TuThorText(text = "Zurücksetzen",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            subScreen = true
        )
        LazyColumn(
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {
            item {
                FilterItem (
                    navController = navController,
                    name = "Hochschule",
                    selectedOptions = selectedUniversities,
                    filterType = FilterType.UNIVERSITY
                )
            }
            item {
                HorizontalDivider(
                    thickness = 2.dp,
                )
            }
            item {
                FilterItem (
                    navController = navController,
                    name = "Studiengang",
                    selectedOptions = selectedFieldOfStudy,
                    filterType = FilterType.FIELDOFSTUDY
                )
            }
            item {
                HorizontalDivider(
                    thickness = 2.dp,
                )
            }
            item {
                FilterItem (
                    navController = navController,
                    name = "Allgemeine Skills / Module",
                    selectedOptions = selectedModules,
                    filterType = FilterType.MODULE,
                    chipColor = MaterialTheme.colorScheme.tertiary
                )
            }
            item {
                HorizontalDivider(
                    thickness = 2.dp,
                )
            }
            /*
            TODO: Ratings (not part of MVP)
            */
            item {
                HourlyRateSlider(
                    initialRate = hourlyRate,
                ) { newRate ->
                    hourlyRate = newRate
                    navController.currentBackStackEntry
                        ?.savedStateHandle
                        ?.set("hourlyRate", newRate)
                }
            }
        }
    }
}