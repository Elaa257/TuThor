package de.thm.mni.tuthor.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.types.FieldOfStudy
import de.thm.mni.tuthor.types.Module
import de.thm.mni.tuthor.types.SelectableItem
import de.thm.mni.tuthor.types.SelectionType
import de.thm.mni.tuthor.types.Skill
import de.thm.mni.tuthor.types.University
import de.thm.mni.tuthor.viewModels.FilterViewModel
import de.thm.mni.tuthor.viewModels.SelectionViewModel
import org.koin.compose.koinInject

@Composable
fun FilterDetailsScreen (
    onBack: () -> Unit,
    type: SelectionType,
    viewModel: FilterViewModel = koinInject(),
    selectionViewModel: SelectionViewModel = koinInject()
) {
    val filter by viewModel.workingFilter.collectAsState()

    val errorMessage by selectionViewModel.errorMessage.collectAsState()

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
        SelectionType.UNIVERSITY -> filter?.universities ?: emptyList()
        SelectionType.FIELDOFSTUDY -> filter?.fieldsOfStudy ?: emptyList()
        SelectionType.MODULE -> filter?.modules ?: emptyList()
        SelectionType.SKILL -> filter?.skills ?: emptyList()
    }

    fun toggle(item: SelectableItem) {
        when (type) {
            SelectionType.UNIVERSITY ->
                viewModel.toggleUniversity(item as University)
            SelectionType.MODULE ->
                viewModel.toggleModule(item as Module)
            SelectionType.FIELDOFSTUDY ->
                viewModel.toggleFieldOfStudy(item as FieldOfStudy)

            SelectionType.SKILL -> viewModel.toggleSkill(item as Skill)
        }
    }

    errorMessage?.let {
        Spacer(Modifier.height(10.dp))
        TuThorText(modifier = Modifier.fillMaxWidth(), text = it, textColor = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center )
    }

    SelectionListScreen(
        title = type.title,
        items = options,
        selectedItems = selected,
        onItemToggle = ::toggle,
        onBack = onBack
    )
}