package de.thm.mni.tuthor.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.thm.mni.tuthor.components.EmptyChatsCard
import de.thm.mni.tuthor.components.SmallProfileImage
import de.thm.mni.tuthor.components.TuThorText
import de.thm.mni.tuthor.components.TuThorTopBar
import de.thm.mni.tuthor.util.plainText
import de.thm.mni.tuthor.viewModels.MessagesOverviewViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun MessagesScreen(
    onChatClick: (Int) -> Unit,
    onSearchTuThorClick: () ->Unit,
    messagesViewModel: MessagesOverviewViewModel = koinViewModel()
) {
    val chats = messagesViewModel.chats.collectAsState().value

    val currentUser by messagesViewModel.user.collectAsState()

    LaunchedEffect(Unit) {
        messagesViewModel.startListeningOverview()
        messagesViewModel.loadChats()
    }


    DisposableEffect(Unit) {
        onDispose {
            messagesViewModel.disconnectSocket()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        TuThorTopBar(
            text = "Chats"
        )

        if(chats?.isEmpty() == true) {
            EmptyChatsCard(
                onSearchTuThorClick = onSearchTuThorClick
            )
        }

        LazyColumn(
            modifier = Modifier.padding(11.dp)
        ) {
            chats?.let { it ->
                itemsIndexed(it) { index, chat ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {onChatClick(chat.chatId)}
                            .padding(start = 8.dp, end = 8.dp, top = 16.dp, bottom = 16.dp)
                    ) {

                        SmallProfileImage(
                            imageUrl = chat.otherUser.profilePicture
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(
                            modifier = Modifier
                                .padding(top = 12.dp, bottom = 14.dp)
                        ) {
                            TuThorText(
                                text = chat.otherUser.name,
                                style = MaterialTheme.typography.titleMedium,
                            )

                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (chat.lastMessage?.sender != currentUser?.id && chat.lastMessage?.isRead != null && chat.lastMessage?.isRead == false) {
                                    Box(
                                        modifier = Modifier.padding(end = 8.dp,top = 10.dp)
                                    ) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = CircleShape,
                                            modifier = Modifier.size(8.dp)
                                        ) {}
                                    }
                                }

                                Text(
                                    text = chat.lastMessage?.content?.plainText() ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(top = 10.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (index < chats.lastIndex) {
                        HorizontalDivider(
                            thickness = 2.dp,
                        )
                    }
                }

            }
        }

    }
}