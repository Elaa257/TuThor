package de.thm.mni.tuthor

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.thm.mni.tuthor.components.ImageUploader
import de.thm.mni.tuthor.components.ProfileImage
import de.thm.mni.tuthor.components.SmallButton
import de.thm.mni.tuthor.components.TuThorDropdown
import de.thm.mni.tuthor.components.TuThorMenu
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.components.TuThorTextField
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
    val currentUser by profileViewModel.user.collectAsState()

    val universities by profileViewModel.universities.collectAsState()
    val fieldsOfStudy by profileViewModel.fieldsOfStudy.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            if (currentUser == null) {
                CircularProgressIndicator()
            } else {
                currentUser?.let { user ->

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Zurück",
                            modifier = Modifier
                                .size(30.dp)
                                .clickable(onClick = { navController.navigate("privateUser") })
                        )

                        Box (
                            modifier = Modifier.align(Alignment.TopEnd)
                        ){
                            TuThorMenu(
                                /*TODO: add check do really want to delete?*/
                                menuItems = listOf(
                                    MenuItem("Account löschen") {
                                        authViewModel.deleteProfile(user.id)
                                    })
                            )
                        }
                    }

                    // profile image
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ProfileImage(
                            imageUrl = user.profileImageUrl
                        )

                        /*TODO: if nothing is seleected nothing is shown*/
                        ImageUploader(
                            onSelected = { uri ->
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
            }
        }
    }
}
