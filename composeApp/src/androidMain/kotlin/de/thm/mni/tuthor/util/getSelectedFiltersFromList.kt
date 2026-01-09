package de.thm.mni.tuthor.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import de.thm.mni.tuthor.types.FilterType
import androidx.compose.runtime.State


// Saves selected options in SavedStateHandle
object FilterKeys {
    fun resultKey(type: FilterType) = "filter_result_${type.title}"
}

@Composable
fun getCurrentSelectedOptions(
    navController: NavController,
    type: FilterType
): State<Set<String>> {
    return navController.currentBackStackEntry
        ?.savedStateHandle
        ?.getStateFlow<Set<String>>(FilterKeys.resultKey(type), emptySet())
        ?.collectAsState()
        ?: remember { mutableStateOf(emptySet()) }
}

@Composable
fun getPreviousSelectedOptions(
    navController: NavController,
    type: FilterType
): State<Set<String>> {
    return navController.previousBackStackEntry
        ?.savedStateHandle
        ?.getStateFlow<Set<String>>(FilterKeys.resultKey(type), emptySet())
        ?.collectAsState()
        ?: remember { mutableStateOf(emptySet()) }
}