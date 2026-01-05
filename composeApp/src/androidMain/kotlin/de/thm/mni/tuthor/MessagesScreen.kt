package de.thm.mni.tuthor

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import de.thm.mni.tuthor.components.TuThorTopBar
import de.thm.mni.tuthor.theme.lightText
import de.thm.mni.tuthor.theme.turquoiseAccent

/*TODO: Replace*/
class Chat(
    val id : Int,
    val user1: String = "Günther",
    val user2: String = "Jürgen",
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

    var selectionMode by remember { mutableStateOf(false) }
    val selectedChats = remember { mutableStateMapOf<Int, Boolean>() }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        TuThorTopBar(
            text = if (selectionMode) "Auswahl" else "Chats",
            menuItems = listOf("Chats löschen"),
            onMenuItemClick = {
                selectionMode = !selectionMode
                if (!selectionMode) selectedChats.clear()
            }
        )

        if (selectionMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, end = 18.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = lightText,
                    modifier = Modifier
                        .size(30.dp)
                        .clickable {
                            {/*TODO: call Delete Chats*/}
                            selectionMode = !selectionMode }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.padding(11.dp)
        ) {
            itemsIndexed(chats) { index, chat ->

                val isSelected = selectedChats[chat.id] == true

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (selectionMode) {
                            selectedChats[chat.id] = !isSelected
                        } else {
                            navController.navigate("chat")
                            /*TODO: navigate to specific chat*/ }}
                        .padding(start = 8.dp, end = 8.dp, top = 16.dp, bottom = 16.dp)
                ) {
                    if (selectionMode) {
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = {
                                selectedChats[chat.id] = it
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = turquoiseAccent,
                                checkmarkColor = lightText
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Image(
                        painter = painterResource(id = R.drawable.drachenfrucht),
                        contentDescription = "Logo",
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(
                        modifier = Modifier
                            .padding(top = 12.dp, bottom = 14.dp)
                    ) {
                        Text(
                            text = chat.user1,
                            color = lightText,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = chat.lastMessage,
                            color = lightText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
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