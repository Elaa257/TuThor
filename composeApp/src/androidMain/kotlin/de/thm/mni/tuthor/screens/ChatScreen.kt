package de.thm.mni.tuthor.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import de.thm.mni.tuthor.components.ChatInput
import de.thm.mni.tuthor.components.ClearSearchOnEnter
import de.thm.mni.tuthor.components.MessageBubble
import de.thm.mni.tuthor.components.TuThorTopBar
import de.thm.mni.tuthor.util.rememberImeVisible
import de.thm.mni.tuthor.viewModels.ChatViewModel


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatScreen(
    chatViewModel: ChatViewModel,
    onBack: () -> Unit,
    onTopBarClick: (Int) -> Unit
) {
    ClearSearchOnEnter()

    val messages = chatViewModel.messages.collectAsState().value
    val currentUser = chatViewModel.user.collectAsState().value

    val chat = chatViewModel.chat.collectAsState().value

    val listState = rememberLazyListState()
    var initialScrollDone by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        chatViewModel.connectSocket()
    }

    val imeVisible = rememberImeVisible()

    val offsetPx = with(LocalDensity.current) { 20.dp.toPx() }.toInt()

    LaunchedEffect(imeVisible) {
        if (imeVisible && messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
            val lastIndex = messages.lastIndex

            listState.animateScrollToItem(lastIndex, scrollOffset = offsetPx)
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isEmpty()) return@LaunchedEffect

        if (!initialScrollDone) {
            listState.scrollToItem(messages.lastIndex)
            initialScrollDone = true
        } else {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }


    DisposableEffect(Unit) {
        onDispose {
            chatViewModel.disconnectSocket()
        }
    }

    Scaffold(
        topBar = {
            TuThorTopBar(
                text = chat?.otherUser?.name ?: "",
                onIconClick = onBack,
                onClick = {
                    chat?.let {
                        onTopBarClick(it.otherUser.id)
                    }
                }
            )
        },

        contentWindowInsets = ScaffoldDefaults
            .contentWindowInsets
            .exclude(WindowInsets.navigationBars)
            .exclude(WindowInsets.ime),
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize().padding(paddingValues)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 6.dp),
                reverseLayout = false
            ) {
                currentUser?.let { user ->
                    items(
                        messages,
                        key = { it.id }
                    ) { message ->
                        MessageBubble(
                            message, user.id,
                            onAccept = {
                                chatViewModel.updateRequest(
                                    sessionId = message.request?.session?.id,
                                    bookingUserId = message.sender,
                                    sessionRequestId = message.request?.id,
                                    accepted = true
                                )
                            },
                            onDecline = {
                                chatViewModel.updateRequest(
                                sessionId = message.request?.session?.id,
                                bookingUserId = message.sender,
                                sessionRequestId = message.request?.id,
                                accepted = false
                            )}
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
            ChatInput(
                modifier = Modifier.fillMaxWidth().imePadding()
            ) { text ->
                chatViewModel.sendMessage(text)
            }
        }
    }
}