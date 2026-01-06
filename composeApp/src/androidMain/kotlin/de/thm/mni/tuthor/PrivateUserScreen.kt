package de.thm.mni.tuthor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import de.thm.mni.tuthor.components.ProfileImage
import de.thm.mni.tuthor.components.TuThorButton
import de.thm.mni.tuthor.components.TuThorCard
import de.thm.mni.tuthor.components.TuThorMenu
import de.thm.mni.tuthor.components.TuThorOutlinedCard
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.theme.darkText
import de.thm.mni.tuthor.theme.turquoiseAccent


/*TODO: Replace*/
class User(
    val id : Int,
    val name: String = "Max Mustermann",
    val fieldOfStudy: String = "Master Informatik",
    val university: String = "Technische Hochschule Mittelhessen",
    val isTuThor: Boolean = true /*TODO: check whether user has modules etc.*/
) {}

@Composable
fun PrivateUserScreen(navController: NavController) {
    val user = User(1)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        item {
            TuThorCard {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        ProfileImage()
                        Box (
                            modifier = Modifier.align(Alignment.TopEnd)
                        ){
                            TuThorMenu(
                                menuItems = listOf("Profil bearbeiten", "Abmelden", "Account löschen"),
                                onMenuItemClick =
                                    { /*TODO: add function*/ }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row {
                        TuThorText(
                            text = user.name,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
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
                if(user.isTuThor) {
                    /*TODO: continue*/
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row {
                            TuThorText(
                                text = "Deine Angaben"
                            )
                        }

                        HorizontalDivider(
                            thickness = 2.dp,
                            color = darkText,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(darkText)
                        )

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
                } else {
                    Column (
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ){
                        TuThorOutlinedCard {
                            TuThorText(
                                text = "Teile dein Wissen als TuThor oder TuThorin!",
                                fontSize = 18.sp,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(30.dp))

                        TuThorButton(
                            text = "Module auswählen",
                            backgroundColor = turquoiseAccent,
                            maxWidth = 0.9f,
                            height = 45.dp,
                            fontWeight = FontWeight.Medium,
                            onClick = {/*TODO*/}
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}