package de.thm.mni.tuthor

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.components.TuThorTopBar
import de.thm.mni.tuthor.types.FilterType
import de.thm.mni.tuthor.util.FilterKeys
import de.thm.mni.tuthor.util.getPreviousSelectedOptions

@Composable
fun FilterDetailsScreen (
    navController: NavController,
    type: FilterType
) {
    val previousSelection = getPreviousSelectedOptions(navController, type)

    var selectedOptions by remember { mutableStateOf(previousSelection) }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        TuThorTopBar(
            text = type.title,
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Zurück",
                    modifier = Modifier
                        .size(30.dp)
                        .clickable {
                            navController.previousBackStackEntry
                                ?.savedStateHandle
                                ?.set(FilterKeys.resultKey(type), selectedOptions.value)
                            navController.popBackStack()
                        }
                )
            },
            subScreen = true
        )
        LazyColumn {
            itemsIndexed(type.options) { index, option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val newSet =
                                if (selectedOptions.value.contains(option)) {
                                    selectedOptions.value - option
                                } else {
                                    selectedOptions.value + option
                                }
                            navController.previousBackStackEntry
                                ?.savedStateHandle
                                ?.set(FilterKeys.resultKey(type), newSet)
                        }
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TuThorText(
                        text = option,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    if(option in selectedOptions.value) {
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected",
                            modifier = Modifier
                                .size(20.dp)
                        )
                    }
                }
                HorizontalDivider(
                    thickness = 2.dp,
                )
            }
        }
    }
}