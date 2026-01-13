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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.thm.mni.tuthor.components.ProfileImage
import de.thm.mni.tuthor.components.SmallButton
import de.thm.mni.tuthor.components.TuThorCard
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.components.TuThorTopBar
import de.thm.mni.tuthor.types.User

val user = User(1) //TODO use real User

@Composable
fun BookingScreen(navController : NavController){
    var selectedDay : Int
    LazyColumn(modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 18.dp)) {
        item {
            TuThorCard {
                TuThorTopBar(text = "Terminauswahl", icon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Zurück",
                        modifier = Modifier
                            .size(30.dp)
                            .clickable(onClick = { navController.navigate("user/${user.id}") })
                    )
                }
                )
                TuThorCard{
                    Row(){
                        Box(modifier = Modifier
                            .clickable{
                                selectedDay =

                        }){}
                    }


                }

        }
    }

}
}
