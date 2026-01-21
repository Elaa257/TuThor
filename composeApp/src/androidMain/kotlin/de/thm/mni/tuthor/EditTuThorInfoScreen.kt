package de.thm.mni.tuthor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.thm.mni.tuthor.components.InfoChip
import de.thm.mni.tuthor.components.SmallButton
import de.thm.mni.tuthor.components.TuThorMenu
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.components.TuThorTextField
import de.thm.mni.tuthor.components.TuthorAlertDialog
import de.thm.mni.tuthor.types.MenuItem
import de.thm.mni.tuthor.types.SelectionType
import de.thm.mni.tuthor.viewModels.ProfileViewModel
import org.koin.compose.koinInject

@Composable
fun EditTuThorInfoScreen(
    navController: NavController,
    profileViewModel: ProfileViewModel = koinInject()
) {
    val editingUser = profileViewModel.workingUser.collectAsState().value

    LaunchedEffect(Unit) {
        if (editingUser == null) {
            profileViewModel.startEditing()
        }
    }

    val errorMessage by profileViewModel.errorMessage.collectAsState()

    var showConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            if (editingUser == null) {
                CircularProgressIndicator()
            } else {
                editingUser.let { user ->

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        IconButton(
                            onClick = {
                                profileViewModel.discardChanges()
                                navController.navigate("privateUser")
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Zurück",
                                modifier = Modifier
                                    .size(30.dp)
                            )
                        }

                        Box (
                            modifier = Modifier.align(Alignment.TopEnd)
                        ){
                            TuThorMenu(
                                menuItems = listOf(
                                    MenuItem("TuThor-Einträge löschen") {
                                        showConfirm = true
                                    })
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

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

                        TuThorText(
                            text = if(user.isTuThor())
                                "Ergänze oder passe deine TuThor-Infos an"
                            else
                                "Trag deine Skills ein und starte als TuThor",
                            style = MaterialTheme.typography.labelMedium,
                            textAlign = TextAlign.Center,
                            textColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                        )
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Spacer(Modifier.height(30.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(0.6f)) {
                                TuThorText(text = "Stundenlohn", modifier = Modifier.padding(bottom = 7.dp))
                                TuThorTextField(
                                    value = profileViewModel.payPerHourInput ?: if(user.payPerHour != null) user.payPerHour.toString() else "",
                                    onValueChange = { profileViewModel.onPayPerHourChange(it) },
                                    placeholder = "Stundenlohn",
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number
                                    ),
                                    trailingIcon = {
                                        TuThorText(text = "€")
                                    }
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(0.4f)
                            ) {
                                TuThorText(text = "Deine Termine", modifier = Modifier.padding(bottom = 7.dp))
                                FloatingActionButton(
                                    onClick = {navController.navigate("sessions")},
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.calendar_month),
                                        contentDescription = "Termine"
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TuThorText(text = "Allgemeine Skills")
                            IconButton(onClick = { navController.navigate("info_details/${SelectionType.SKILL}") }) {
                                Icon(Icons.Default.Add, contentDescription = "Skills hinzufügen")
                            }
                        }
                        FlowRow(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 15.dp, start = 5.dp, end = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            user.commonSkills.forEach { skill ->
                                InfoChip(
                                    text = skill.name,
                                    onClick = {profileViewModel.toggleSkill(skill)}
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TuThorText(text = "Fachspezifische Module")
                            IconButton(onClick = { navController.navigate("info_details/${SelectionType.MODULE}") }) {
                                Icon(Icons.Default.Add, contentDescription = "Module hinzufügen")
                            }
                        }
                        FlowRow(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 30.dp, start = 5.dp, end = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            user.modules.forEach { module ->
                                InfoChip(
                                    text = module.name,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    onClick = {profileViewModel.toggleModule(module)}
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    errorMessage?.let {
                        TuThorText(modifier = Modifier.fillMaxWidth(), text = it, textColor = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center )
                        Spacer(Modifier.height(10.dp))
                    }

                    // Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        SmallButton(
                            text = "Abbrechen",
                            backgroundColor = MaterialTheme.colorScheme.surfaceVariant,
                            onClick = {
                                profileViewModel.discardChanges()
                                navController.navigate("privateUser")
                            }
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        SmallButton(
                            text = "Speichern",
                            backgroundColor = MaterialTheme.colorScheme.primary,
                            onClick = {
                                profileViewModel.saveProfile()
                                navController.navigate("privateUser")
                            }
                        )
                    }
                }

        }

    }}


    if (editingUser?.isTuThor() == true && showConfirm) {
        TuthorAlertDialog(
            onConfirm = {
                profileViewModel.removeTuThor()
                showConfirm = false
            },
            onDismiss = { showConfirm = false },
            title = "TuThor-Einträge löschen",
            text = {
                TuThorText(text = "Bist du sicher, dass du alle Einträge löschen möchtest? Danach wirst du nicht mehr in der Suche angezeigt und erhältst keine Match-Anfragen mehr."
                )
            }
        )
    }
}
