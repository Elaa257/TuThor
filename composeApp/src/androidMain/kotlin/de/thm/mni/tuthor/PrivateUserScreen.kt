package de.thm.mni.tuthor

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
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
import de.thm.mni.tuthor.theme.darkDetails
import de.thm.mni.tuthor.theme.darkText
import de.thm.mni.tuthor.theme.lightText
import de.thm.mni.tuthor.theme.turquoiseAccent


/*TODO: Replace*/
class User(
    val id : Int,
    val name: String = "Max Mustermann",
    val fieldOfStudy: String = "Master Informatik",
    val university: String = "Technische Hochschule Mittelhessen",
    val isTuThor: Boolean = true /*TODO: check whether user has modules etc.*/,
    val stars: Float = 4.0f,
    val numberOfReviews: Int = 15,
    val payPerHour: Int = 20,
    val commonSkills: List<String> = listOf("Mathematik", "LaTex"),
    val modules: List<String> = listOf("Lineare Algebra", "Softwaretechnik")
    )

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
                    Column (
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row (
                            modifier = Modifier.fillMaxWidth().padding(start = 10.dp, top = 10.dp, bottom = 7.dp),
                        ) {
                            TuThorText(
                                text = "Deine Angaben",
                                fontWeight = FontWeight.Bold
                            )
                        }

                        HorizontalDivider(
                            thickness = 1.dp,
                            color = darkDetails,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(darkText)
                        )

                        Column (
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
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
                                        Icon(
                                            imageVector = Icons.Filled.Star,
                                            contentDescription = "Stars",
                                            tint = lightText,
                                            modifier = Modifier
                                                .size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        TuThorText(
                                            text = user.stars.toString() + " (" + user.numberOfReviews.toString() + ")",
                                            fontSize = 16.sp,
                                            textAlign = TextAlign.Center,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.money_bag),
                                            contentDescription = "Pay per hour",
                                            tint = lightText,
                                            modifier = Modifier
                                                .size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        TuThorText(
                                            text = user.payPerHour.toString() + " €/h",
                                            fontSize = 16.sp,
                                            textAlign = TextAlign.Center,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Row (
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                TuThorOutlinedCard (
                                    modifier = Modifier.weight(1f)
                                ) {
                                    TuThorText(
                                        text = "Allgemein",
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                TuThorOutlinedCard (
                                    modifier = Modifier.weight(1f)
                                ) {
                                    TuThorText(
                                        text = "Fachspezifisch",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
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