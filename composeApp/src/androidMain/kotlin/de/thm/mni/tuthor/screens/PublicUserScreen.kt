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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import de.thm.mni.tuthor.R
import de.thm.mni.tuthor.components.ProfileImage
import de.thm.mni.tuthor.components.SkillCardColumn
import de.thm.mni.tuthor.components.SkillCardFlowRow
import de.thm.mni.tuthor.components.SmallButton
import de.thm.mni.tuthor.components.TuThorCard
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.viewModels.PublicProfileViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicUserScreen(
    onBack: () -> Unit,
    onBookingClick: (Int) -> Unit,
    onChatClick: (Int) -> Unit,
    profileViewModel: PublicProfileViewModel = koinViewModel()
) {
    val userById by profileViewModel.user.collectAsState()

    val errorMessage by profileViewModel.errorMessage.collectAsState()

    errorMessage?.let {
        TuThorText(modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp), text = it, textColor = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center )
    }

    userById?.let {user ->
        val hasCommon = user.commonSkills.isNotEmpty()
        val hasModules = user.modules.isNotEmpty()
        Box {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 20.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth().height(30.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        IconButton(
                            onClick = onBack
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Zurück",
                                modifier = Modifier
                                    .size(30.dp)
                            )
                        }
                    }

                    TuThorCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                            ) {
                                ProfileImage(user.profileImageUrl)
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
                            Spacer(modifier = Modifier.height(35.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                SmallButton(
                                    text = "Freie Termine",
                                    backgroundColor = MaterialTheme.colorScheme.primary,
                                    shape = MaterialTheme.shapes.large,
                                    style = MaterialTheme.typography.bodySmall,
                                    padding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    onClick = {onBookingClick(user.id)},
                                    textColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.width(17.dp))
                                SmallButton(
                                    text = "Nachricht",
                                    backgroundColor = MaterialTheme.colorScheme.primary,
                                    shape = MaterialTheme.shapes.large,
                                    style = MaterialTheme.typography.bodySmall,
                                    padding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    onClick = {
                                        profileViewModel.createOrGetChat(user.id) { chatId ->
                                            onChatClick(chatId)
                                        }
                                    },
                                    textColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    if (user.payPerHour != null) {
                        TuThorCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        start = 15.dp,
                                        top = 10.dp,
                                        bottom = 10.dp,
                                        end = 25.dp
                                    ),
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
                                    items = user.commonSkills
                                )

                                SkillCardColumn(
                                    modifier = Modifier.weight(1f),
                                    title = "Fachspezifisch",
                                    items = user.modules,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        } else {
                            if (hasCommon) {
                                SkillCardFlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    title = "Allgemein",
                                    items = user.commonSkills
                                )
                            }
                            if (hasModules) {
                                SkillCardFlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    title = "Fachspezifisch",
                                    items = user.modules,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}