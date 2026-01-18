package de.thm.mni.tuthor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import de.thm.mni.tuthor.types.FieldOfStudy
import de.thm.mni.tuthor.types.Module
import de.thm.mni.tuthor.types.SelectableItem
import de.thm.mni.tuthor.types.SelectionType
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
        SelectionType.SKILL -> TODO()
    }

    val selected = when (type) {
        SelectionType.UNIVERSITY -> filter?.universities ?: emptyList()
        SelectionType.FIELDOFSTUDY -> filter?.fieldsOfStudy ?: emptyList()
        SelectionType.MODULE -> filter?.modules ?: emptyList()
        SelectionType.SKILL -> TODO()
    }

    fun toggle(item: SelectableItem) {
        when (type) {
            SelectionType.UNIVERSITY ->
                viewModel.toggleUniversity(item as University)
            SelectionType.MODULE ->
                viewModel.toggleModule(item as Module)
            SelectionType.FIELDOFSTUDY ->
                viewModel.toggleFieldOfStudy(item as FieldOfStudy)

            SelectionType.SKILL -> TODO()
        }
    }

    SelectionListScreen(
        title = type.title,
        items = options,
        selectedItems = selected,
        onItemToggle = ::toggle,
        onBack = { navController.popBackStack() }
    )
}