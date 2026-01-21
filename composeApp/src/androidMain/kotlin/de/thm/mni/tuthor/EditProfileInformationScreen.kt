package de.thm.mni.tuthor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.thm.mni.tuthor.components.ImageUploader
import de.thm.mni.tuthor.components.ProfileImage
import de.thm.mni.tuthor.components.SmallButton
import de.thm.mni.tuthor.components.TuThorDropdown
import de.thm.mni.tuthor.components.TuThorMenu
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.components.TuThorTextField
import de.thm.mni.tuthor.components.TuthorAlertDialog
import de.thm.mni.tuthor.types.MenuItem
import de.thm.mni.tuthor.viewModels.AuthViewModel
import de.thm.mni.tuthor.viewModels.ProfileViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun EditProfileInformationScreen(
    navController: NavController,
    authViewModel: AuthViewModel = koinInject(),
    profileViewModel: ProfileViewModel = koinViewModel()
) {
    val editingUser = profileViewModel.workingUser.collectAsState().value

    LaunchedEffect(editingUser) {
        if (editingUser == null) {
            profileViewModel.startEditing()
        }
    }

    val universities by profileViewModel.universities.collectAsState()
    val fieldsOfStudy by profileViewModel.fieldsOfStudy.collectAsState()

    val errorMessage by profileViewModel.errorMessage.collectAsState()

    var showDeleteDialog by remember { mutableStateOf(false) }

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
                                    MenuItem("Account löschen") {
                                        showDeleteDialog = true
                                    })
                            )
                        }
                    }

                    // profile image
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ProfileImage(
                            imageUrl = user.profileImageUrl
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 30.dp, bottom = 30.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            if (!user.profileImageUrl.isNullOrEmpty()) {
                                SmallButton(
                                    text = "Profilbild entfernen",
                                    backgroundColor = MaterialTheme.colorScheme.errorContainer,
                                    onClick = { profileViewModel.updateProfileImage(null) },
                                    textColor = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                            }

                            ImageUploader(
                                onSelected = { uri ->
                                    if (uri != null) {
                                        profileViewModel.updateProfileImage(uri.toString())
                                    }
                                }
                            )
                        }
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
                            value = user.university.name,
                            options = universities,
                            labelProvider = { it.name },
                            onClick = {
                                profileViewModel.updateUniversity(it)
                            }
                        )

                        TuThorText(text = "Studiengang")
                        TuThorDropdown(
                            value = user.fieldOfStudy.name,
                            options = fieldsOfStudy,
                            labelProvider = { it.name },
                            onClick = {
                                profileViewModel.updateFieldOfStudy(it)
                            }
                        )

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
                                    profileViewModel.saveProfile{
                                        navController.navigate("privateUser")
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        TuthorAlertDialog(
            onConfirm = {
                authViewModel.deleteProfile(editingUser!!.id)
                showDeleteDialog = false
            },
            onDismiss = { showDeleteDialog = false },
            title = "Account löschen",
            text = {
                TuThorText(text = "Bist du sicher, dass du deinen Account löschen willst? Diese Aktion kann nicht rückgängig gemacht werden."
                )
            })
    }

}
