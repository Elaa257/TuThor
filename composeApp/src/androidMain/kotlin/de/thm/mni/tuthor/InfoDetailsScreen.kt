package de.thm.mni.tuthor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import de.thm.mni.tuthor.types.Module
import de.thm.mni.tuthor.types.SelectableItem
import de.thm.mni.tuthor.types.SelectionType
import de.thm.mni.tuthor.types.Skill
import de.thm.mni.tuthor.viewModels.ProfileViewModel
import de.thm.mni.tuthor.viewModels.SelectionViewModel
import org.koin.compose.koinInject

@Composable
fun InfoDetailsScreen (
    navController: NavController,
    type: SelectionType,
    viewModel: ProfileViewModel = koinInject(),
    selectionViewModel: SelectionViewModel = koinInject()
) {
    val currentUser = viewModel.workingUser.collectAsState().value

    val universities by selectionViewModel.universities.collectAsState()
    val fieldsOfStudy by selectionViewModel.fieldsOfStudy.collectAsState()
    val modules by selectionViewModel.modules.collectAsState()
    val skills by selectionViewModel.skills.collectAsState()

    val options: List<SelectableItem> = when (type) {
        SelectionType.UNIVERSITY -> universities
        SelectionType.FIELDOFSTUDY -> fieldsOfStudy
        SelectionType.MODULE -> modules
        SelectionType.SKILL -> skills
    }

    val selected = when (type) {
        SelectionType.MODULE -> currentUser?.modules ?: emptyList()
        SelectionType.SKILL -> currentUser?.commonSkills ?: emptyList()
        SelectionType.UNIVERSITY -> TODO()
        SelectionType.FIELDOFSTUDY -> TODO()
    }

    fun toggle(item: SelectableItem) {
        when (type) {
            SelectionType.UNIVERSITY ->
                TODO()
            SelectionType.MODULE ->
                viewModel.toggleModule(item as Module)
            SelectionType.FIELDOFSTUDY -> TODO()
            SelectionType.SKILL ->
                viewModel.toggleSkill(item as Skill)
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