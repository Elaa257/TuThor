package de.thm.mni.tuthor

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.thm.mni.tuthor.components.InfoChip
import de.thm.mni.tuthor.components.ProfileImage
import de.thm.mni.tuthor.components.TuThorButton
import de.thm.mni.tuthor.components.TuThorCard
import de.thm.mni.tuthor.components.TuThorMenu
import de.thm.mni.tuthor.components.TuThorOutlinedCard
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.types.MenuItem
import de.thm.mni.tuthor.viewModels.AuthViewModel
import de.thm.mni.tuthor.viewModels.ProfileViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun PrivateUserScreen(
    navController: NavController,
    authViewModel: AuthViewModel = koinInject(),
    profileViewModel: ProfileViewModel = koinViewModel()
) {
    val currentUser by profileViewModel.user.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
    ) {
        if (currentUser == null) {
            item {
                CircularProgressIndicator()
            }
        } else { currentUser?.let { user ->
        item {
            TuThorCard(
                onClick = {
                    navController.navigate("editProfileInfo")
                }
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        ProfileImage(imageUrl = user.profileImageUrl)
                        Box (
                            modifier = Modifier.align(Alignment.TopEnd)
                        ){
                            TuThorMenu(
                                menuItems = listOf(
                                    MenuItem("Profil bearbeiten") {
                                        navController.navigate("editProfileInfo")
                                    },
                                    MenuItem("Abmelden") {
                                        authViewModel.logout()
                                    })

                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row {
                        TuThorText(
                            text = user.name,
                            style = MaterialTheme.typography.displayMedium
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row {
                        TuThorText(
                            text = user.fieldOfStudy
                        )
                    }
                    Row {
                        TuThorText(
                            text = user.university
                        )
                    }
                }
            }

            TuThorCard {
                if(user.isTuThor()) {
                    Column (
                        modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
                    ) {
                        Row (
                            modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 20.dp, top = 10.dp, bottom = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TuThorText(
                                text = "Deine Angaben",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "TuThorangaben bearbeiten",
                                modifier = Modifier
                                    .size(20.dp).clickable{
                                        navController.navigate("editTuthorInfo")
                                    }
                            )
                        }

                        HorizontalDivider(
                            thickness = 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                        )

                        Column (
                            modifier = Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 10.dp, start = 10.dp, end = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            TuThorOutlinedCard (
                                contentPadding = PaddingValues(
                                    start = 15.dp,
                                    top = 9.dp,
                                    end = 15.dp,
                                    bottom = 9.dp
                                )
                            ) {
                                Row (
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TuThorText(
                                            text = "Stundenlohn",
                                            style = MaterialTheme.typography.bodyMedium,
                                            textAlign = TextAlign.Center
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.discount),
                                            contentDescription = "Pay per hour",
                                            modifier = Modifier
                                                .size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        TuThorText(
                                            text = user.payPerHour.toString() + " €/h",
                                            style = MaterialTheme.typography.bodyMedium,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }

                            }

                            Spacer(modifier = Modifier.height(15.dp))

                            Row (
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                TuThorOutlinedCard (
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(
                                        start = 8.dp,
                                        top = 10.dp,
                                        end = 5.dp,
                                        bottom = 20.dp
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 4.dp)
                                    ) {
                                        TuThorText(
                                            text = "Allgemein",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            user.commonSkills.forEach { skill ->
                                                InfoChip(
                                                    text = skill
                                                )
                                            }
                                        }
                                    }
                                }

                                TuThorOutlinedCard (
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(
                                        start = 8.dp,
                                        top = 10.dp,
                                        end = 5.dp,
                                        bottom = 20.dp
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                    ) {
                                        TuThorText(
                                            text = "Fachspezifisch",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            user.modules.forEach { module ->
                                                InfoChip(
                                                    text = module,
                                                    color = MaterialTheme.colorScheme.tertiary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Column (
                        modifier = Modifier.fillMaxWidth().padding(top = 15.dp, bottom = 10.dp, start = 10.dp, end = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ){
                        TuThorOutlinedCard {
                            TuThorText(
                                text = "Teile dein Wissen als TuThor oder TuThorin!",
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        Spacer(modifier = Modifier.height(30.dp))

                        TuThorButton(
                            text = "Profil erweitern",
                            backgroundColor = MaterialTheme.colorScheme.primary,
                            maxWidth = 0.9f,
                            height = 45.dp,
                            textStyle = MaterialTheme.typography.labelMedium,
                            onClick = {navController.navigate("editProfile")}
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}}}