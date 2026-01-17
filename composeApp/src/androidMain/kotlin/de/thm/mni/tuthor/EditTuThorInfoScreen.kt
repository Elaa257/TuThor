package de.thm.mni.tuthor

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.thm.mni.tuthor.components.InfoChip
import de.thm.mni.tuthor.components.SmallButton
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.components.TuThorTextField
import de.thm.mni.tuthor.viewModels.ProfileViewModel
import de.thm.mni.tuthor.viewModels.SelectionViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun EditTuThorInfoScreen(
    navController: NavController,
    profileViewModel: ProfileViewModel = koinViewModel(),
    selectionViewModel: SelectionViewModel = koinInject(),
) {
    val currentUser by profileViewModel.user.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            if (currentUser == null) {
                CircularProgressIndicator()
            } else { currentUser?.let { user ->
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Zurück",
                    modifier = Modifier
                        .size(30.dp)
                        .clickable(onClick = { navController.navigate("privateUser") })
                )

                Spacer(Modifier.height(30.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TuThorText(
                        text = if(user.isTuThor()) "Angaben bearbeiten" else "Ready to teach?",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    TuThorText(
                        text = if(user.isTuThor())
                            "Ergänze oder passe deine TuThor-Infos an"
                        else
                            "Trag deine Skills ein und starte als TuThor",
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center,
                        textColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Spacer(Modifier.height(30.dp))

                    TuThorText(text = "Stundenlohn (€/Stunde)")
                    TuThorTextField(
                        value = profileViewModel.payPerHourInput ?: user.payPerHour.toString(),
                        onValueChange = { profileViewModel.onPayPerHourChange(it) },
                        placeholder = "Stundenlohn",
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        )
                    )

                    TuThorText(text = "Allgemeine Skills")
                    FlowRow(
                        //mainAxisSpacing = 8.dp,
                        //crossAxisSpacing = 8.dp
                    ) {
                        user.commonSkills.forEach { skill ->
                            InfoChip(
                                text = skill.name,
                                //onDelete = { profileViewModel.removeCommonSkill(skill) }
                            )
                        }
                        /*
                        IconButton(onClick = { profileViewModel.addSkill("Neuer Skill") }) {
                            Icon(Icons.Default.Add, contentDescription = "Skill hinzufügen")
                        }*/
                    }

                    TuThorText(text = "Fachspezifische Module")
                    /*
                    FilterItem (
                        navController = navController,
                        name = "Allgemeine Skills / Module",
                        selectedIds = user.modules,
                        selectionType = SelectionType.MODULE,
                        idToLabel = selectionViewModel.modules.value.toIdLabelMap(),
                        chipColor = MaterialTheme.colorScheme.tertiary
                    )*/
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SmallButton(
                        text = "Abbrechen",
                        backgroundColor = MaterialTheme.colorScheme.surfaceVariant,
                        onClick = {}//onCancel,
                        //modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    SmallButton(
                        text = "Speichern",
                        backgroundColor = MaterialTheme.colorScheme.primary,
                        onClick = {
                            profileViewModel.saveProfile()
                            //onSave()
                        },
                        //modifier = Modifier.weight(1f)
                    )
                }
            }

        }

    }}
}
