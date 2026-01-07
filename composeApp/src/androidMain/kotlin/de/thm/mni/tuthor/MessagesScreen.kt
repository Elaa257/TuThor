package de.thm.mni.tuthor

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.thm.mni.tuthor.components.TuThorTopBar
import de.thm.mni.tuthor.theme.lightText

/*TODO: Replace*/
class Chat(
    val id : Int,
    val user1: String = "Günther",
    val lastMessage: String
) {}

@Composable
fun MessagesScreen(navController: NavController) {
    val chats : List<Chat> = listOf(
        Chat(1, lastMessage = "Hallo! Das ist eine seehhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhr lange Testnachricht!"),
        Chat(2, lastMessage = "test"),
        Chat(3, lastMessage = "test"),
        Chat(4, lastMessage = "test"),
    )

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        TuThorTopBar(
            text = "Chats"
        )

        LazyColumn(
            modifier = Modifier.padding(11.dp)
        ) {
            itemsIndexed(chats) { index, chat ->

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            navController.navigate("chat")
                            /*TODO: navigate to specific chat*/ }
                        .padding(start = 8.dp, end = 8.dp, top = 16.dp, bottom = 16.dp)
                ) {

                    Image(
                        painter = painterResource(id = R.drawable.drachenfrucht),
                        contentDescription = "Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(
                        modifier = Modifier
                            .padding(top = 12.dp, bottom = 14.dp)
                    ) {
                        /*TODO: tuthortext*/
                        Text(
                            text = chat.user1,
                            color = lightText,
                            style = MaterialTheme.typography.titleMedium,
                        )

                        /*TODO: tuthortext*/
                        Text(
                            text = chat.lastMessage,
                            color = lightText,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 10.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (index < chats.lastIndex) {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = lightText
                    )
                }
            }
        }
    }
}