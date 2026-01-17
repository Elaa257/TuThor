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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.components.TuThorTopBar
import de.thm.mni.tuthor.types.FieldOfStudy
import de.thm.mni.tuthor.types.Module
import de.thm.mni.tuthor.types.SelectionType
import de.thm.mni.tuthor.types.SelectableItem
import de.thm.mni.tuthor.types.University
import de.thm.mni.tuthor.viewModels.FilterViewModel
import de.thm.mni.tuthor.viewModels.SelectionViewModel
import org.koin.compose.koinInject

@Composable
fun FilterDetailsScreen (
    navController: NavController,
    type: SelectionType,
    viewModel: FilterViewModel = koinInject(),
    selectionViewModel: SelectionViewModel = koinInject()
) {
    val filter by viewModel.workingFilter.collectAsState()

    val universities by selectionViewModel.universities.collectAsState()
    val fieldsOfStudy by selectionViewModel.fieldsOfStudy.collectAsState()
    val modules by selectionViewModel.modules.collectAsState()

    val options: List<SelectableItem> = when (type) {
        SelectionType.UNIVERSITY -> universities
        SelectionType.FIELDOFSTUDY -> fieldsOfStudy
        SelectionType.MODULE -> modules
        /*ToDo: add skill*/
    }

    fun updateSelection(newSet: List<SelectableItem>?) = newSet?.let {
        when (type) {
            SelectionType.UNIVERSITY -> viewModel.updateUniversities(newSet.filterIsInstance<University>())
            SelectionType.MODULE -> viewModel.updateModules(newSet.filterIsInstance<Module>())
            SelectionType.FIELDOFSTUDY -> viewModel.updateFieldsOfStudy(newSet.filterIsInstance<FieldOfStudy>())
        }
    }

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
                            navController.popBackStack()
                        }
                )
            },
            subScreen = true
        )
        LazyColumn {
            itemsIndexed(options) { index, option ->
                val current = when (type) {
                    SelectionType.UNIVERSITY -> filter?.universities ?: listOf()
                    SelectionType.MODULE -> filter?.modules ?: listOf()
                    SelectionType.FIELDOFSTUDY -> filter?.fieldsOfStudy ?: listOf()
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val newSet: List<SelectableItem> = if (option in current) {
                                current - option
                            } else {
                                current + option
                            }
                            updateSelection(newSet)
                        }
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TuThorText(
                        text = option.name,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    if(option in current) {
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
                    color = MaterialTheme.colorScheme.tertiaryContainer
                )
            }
        }
    }
}