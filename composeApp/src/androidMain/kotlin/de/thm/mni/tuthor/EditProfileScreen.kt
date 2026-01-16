package de.thm.mni.tuthor

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.thm.mni.tuthor.components.*
import de.thm.mni.tuthor.viewModels.ProfileViewModel
import org.koin.androidx.compose.koinViewModel
import androidx.compose.runtime.collectAsState

@Composable
fun EditProfileScreen(
    navController: NavController,
    profileViewModel: ProfileViewModel = koinViewModel()
) {
    val currentUser by profileViewModel.user.collectAsState()

    val universities by profileViewModel.universities
    val fieldsOfStudy by profileViewModel.fieldsOfStudy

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

                // profile image
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    ProfileImage(
                        imageUrl = user.profileImageUrl
                    )


                    /*TODO: if nothing is seleected nothing is shown*/
                    ImageUploader(
                        onSelected = {
                                uri ->
                            profileViewModel.updateProfileImage(uri.toString())
                        }
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TuThorText(text = "Name")
                    TuThorTextField(
                        value = user.name,
                        onValueChange = { profileViewModel.updateName(it) },
                        placeholder = "Name"
                    )

                    TuThorText(text = "Bildungseinrichtung")
                    TuThorDropdown(
                        value = user.university,
                        options = universities,
                        labelProvider = {it.name},
                        onClick = {
                            profileViewModel.updateUniversity(it.name)
                        }
                    )

                    TuThorText(text = "Studiengang")
                    TuThorDropdown(
                        value = user.fieldOfStudy,
                        options = fieldsOfStudy,
                        labelProvider = {it.name},
                        onClick = {
                            profileViewModel.updateFieldOfStudy(it.name)
                        }
                    )

                    if(!user.isTuThor()) {
                        TuThorText(text = "Werde TuThor oder TuThorin!")
                    }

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
                                text = skill,
                                //onDelete = { profileViewModel.removeCommonSkill(skill) }
                            )
                        }
                        IconButton(onClick = { profileViewModel.addCommonSkill("Neuer Skill") }) {
                            Icon(Icons.Default.Add, contentDescription = "Skill hinzufügen")
                        }
                    }

                    TuThorText(text = "Fachspezifische Module")
                    FlowRow(
                        //mainAxisSpacing = 8.dp,
                        //crossAxisSpacing = 8.dp
                    ) {
                        user.modules.forEach { module ->
                            InfoChip(
                                text = module,
                                color = MaterialTheme.colorScheme.tertiary,
                                //onDelete = { profileViewModel.removeModule(module) }
                            )
                        }
                        IconButton(onClick = { profileViewModel.addModule("Neues Modul") }) {
                            Icon(Icons.Default.Add, contentDescription = "Modul hinzufügen")
                        }
                    }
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
