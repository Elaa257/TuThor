package de.thm.mni.tuthor.screens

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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import de.thm.mni.tuthor.R
import de.thm.mni.tuthor.auth.AuthState
import de.thm.mni.tuthor.components.ProfileImage
import de.thm.mni.tuthor.components.SkillCardColumn
import de.thm.mni.tuthor.components.SkillCardFlowRow
import de.thm.mni.tuthor.components.SmallButton
import de.thm.mni.tuthor.components.TuThorButton
import de.thm.mni.tuthor.components.TuThorCard
import de.thm.mni.tuthor.components.TuThorMenu
import de.thm.mni.tuthor.components.TuThorOutlinedCard
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.types.MenuItem
import de.thm.mni.tuthor.viewModels.AuthViewModel
import de.thm.mni.tuthor.viewModels.CalendarViewModel
import de.thm.mni.tuthor.viewModels.ProfileViewModel
import org.koin.compose.koinInject

@Composable
fun PrivateUserScreen(
    onEditProfile: () -> Unit,
    onSessionsClick: () -> Unit,
    onEditTuThorInfo: () -> Unit,
    authViewModel: AuthViewModel = koinInject(),
    profileViewModel: ProfileViewModel = koinInject(),
    calendarViewModel: CalendarViewModel = koinInject()
) {
    val errorMessage by profileViewModel.errorMessage.collectAsState()

    val authState by authViewModel.authState.collectAsState()

    LaunchedEffect(authState) {
        when (authState) {
            AuthState.LoggedIn -> profileViewModel.loadProfile()
            AuthState.LoggedOut -> profileViewModel.clear()
            else -> Unit
        }
    }

    val currentUser by profileViewModel.user.collectAsState()

    val hasSessions = calendarViewModel.sessionsByDate.collectAsState().value.isNotEmpty()

    errorMessage?.let {
        TuThorText(modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp), text = it, textColor = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center )
    }

    currentUser?.let { user ->

        val hasCommon = user.commonSkills.isNotEmpty()
        val hasModules = user.modules.isNotEmpty()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp)
        ) {
            item {
                TuThorCard(
                    onClick = onEditProfile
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
                                            onEditProfile()
                                        },
                                        MenuItem("Abmelden") {
                                            authViewModel.logout()
                                        })

                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        TuThorText(
                            text = user.name,
                            style = MaterialTheme.typography.displayMedium,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        TuThorText(
                            text = user.fieldOfStudy.name,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        TuThorText(
                            text = user.university.name,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )

                        if(user.isTuThor() || hasSessions) {
                            Spacer(modifier = Modifier.height(20.dp))

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                SmallButton (
                                    text = "Deine Termine",
                                    backgroundColor = MaterialTheme.colorScheme.primary,
                                    shape = MaterialTheme.shapes.large,
                                    style = MaterialTheme.typography.bodySmall,
                                    padding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    onClick = onSessionsClick,
                                    icon = {
                                        Icon(
                                            painter = painterResource(R.drawable.calendar_month),
                                            contentDescription = "Deine Termine"
                                        )
                                    },
                                    textColor = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }

                TuThorCard {
                    if(user.isTuThor()) {
                        Column (
                            modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
                        ) {
                            Row (
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TuThorText(
                                    text = "Deine Angaben",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                IconButton(
                                    onClick = onEditTuThorInfo
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "TuThorangaben bearbeiten",
                                        modifier = Modifier
                                            .size(20.dp)
                                    )
                                }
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
                                if(user.payPerHour != null) {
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
                                                    text = user.payPerHour.toString() + " €",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }

                                    }

                                    Spacer(modifier = Modifier.height(15.dp))
                                }

                                if (hasCommon || hasModules) {
                                    if (hasCommon && hasModules) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            SkillCardColumn(
                                                modifier = Modifier.weight(1f),
                                                title = "Allgemein",
                                                items = user.commonSkills,
                                                card = { modifier, content ->
                                                    TuThorOutlinedCard(modifier = modifier) {
                                                        content()
                                                    }
                                                }
                                            )

                                            SkillCardColumn(
                                                modifier = Modifier.weight(1f),
                                                title = "Fachspezifisch",
                                                items = user.modules,
                                                color = MaterialTheme.colorScheme.tertiary,
                                                card = { modifier, content ->
                                                    TuThorOutlinedCard(modifier = modifier) {
                                                        content()
                                                    }
                                                }
                                            )
                                        }
                                    } else {
                                        if (hasCommon) {
                                            SkillCardFlowRow(
                                                modifier = Modifier.fillMaxWidth(),
                                                title = "Allgemein",
                                                items = user.commonSkills,
                                                card = { modifier, content ->
                                                    TuThorOutlinedCard(modifier = modifier) {
                                                        content()
                                                    }
                                                }
                                            )
                                        }
                                        if (hasModules) {
                                            SkillCardFlowRow(
                                                modifier = Modifier.fillMaxWidth(),
                                                title = "Fachspezifisch",
                                                items = user.modules,
                                                color = MaterialTheme.colorScheme.tertiary,
                                                card = { modifier, content ->
                                                    TuThorOutlinedCard(modifier = modifier) {
                                                        content()
                                                    }
                                                }

                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Column (
                            modifier = Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 25.dp, start = 10.dp, end = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ){
                            TuThorOutlinedCard (
                                contentPadding = PaddingValues(12.dp)
                            ) {
                                TuThorText(
                                    text = "Teile dein Wissen als TuThor oder TuThorin!",
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            Spacer(modifier = Modifier.height(25.dp))

                            TuThorButton(
                                text = "Profil erweitern",
                                backgroundColor = MaterialTheme.colorScheme.primary,
                                maxWidth = 0.9f,
                                height = 45.dp,
                                textStyle = MaterialTheme.typography.labelMedium,
                                onClick = onEditTuThorInfo
                            )
                        }
                    }
                }
            }
        }
    }
}