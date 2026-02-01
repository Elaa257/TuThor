package de.thm.mni.tuthor.chat

import de.thm.mni.tuthor.auth.AuthenticatedUser
import de.thm.mni.tuthor.auth.Role
import de.thm.mni.tuthor.chat.models.ChatCreateDTO
import de.thm.mni.tuthor.integrationTestBase.ServiceTestIntegration
import de.thm.mni.tuthor.helpers.NotAuthorizedException
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.test.*

class ChatServiceIntegrationTest : ServiceTestIntegration() {
    private val chatService = ChatService()

    @Test
    fun getChat_ReturnsCorrectOtherUser_AlicePerspective() = transaction {
        // Alice (ID 1) looks at her chat with Bob (ID 2), which is Chat ID 1 in seed
        val alice = AuthenticatedUser(1, Role.USER)
        val chatFullView = chatService.getChat(1, alice)

        assertEquals(2, chatFullView.otherUser.id)
        assertEquals("Bob Builder", chatFullView.otherUser.name)
        assertTrue(chatFullView.chat.messages.isNotEmpty())
        rollback()
    }

    @Test
    fun getChat_ReturnsCorrectOtherUser_BobPerspective() = transaction {
        // Bob (ID 2) looks at the same chat
        val bob = AuthenticatedUser(2, Role.USER)
        val chatFullView = chatService.getChat(1, bob)

        assertEquals(1, chatFullView.otherUser.id)
        assertEquals("Alice Freeman", chatFullView.otherUser.name)
        rollback()
    }

    @Test
    fun getChat_UnauthorizedUser_ThrowsException() = transaction {
        // Diana (ID 4) tries to access Alice and Bob's chat (ID 1)
        val diana = AuthenticatedUser(4, Role.USER)

        assertFailsWith<NotAuthorizedException> {
            chatService.getChat(1, diana)
        }
        rollback()
    }

    @Test
    fun addMessage_CreatesRecordAndBroadcasts() = transaction {
        val alice = AuthenticatedUser(1, Role.USER)
        val initialMessageCount = chatService.getChatMessages(alice, 1).size

        val newMessage = chatService.addMessage("Test message", alice, 1)

        assertEquals("Test message", newMessage.content)
        assertEquals(1, newMessage.sender)

        val updatedMessages = chatService.getChatMessages(alice, 1)
        assertEquals(initialMessageCount + 1, updatedMessages.size)
        rollback()
    }

    @Test
    fun getUserChats_ReturnsCorrectSummary() = transaction {
        // Alice (ID 1) has 2 chats in seed (with Bob and Diana)
        val alice = AuthenticatedUser(1, Role.USER)
        val summaries = chatService.getUserChats(alice)

        assertEquals(2, summaries.size)
        // Verify last message from seed for Alice ↔ Bob
        val bobSummary = summaries.find { it.otherUser.id == 2 }
        assertNotNull(bobSummary?.lastMessage)
        assertEquals("That would be awesome, thanks!", bobSummary?.lastMessage?.content)
        rollback()
    }

    @Test
    fun createChat_ReturnsExisting_IfAlreadyExists() = transaction {
        val alice = AuthenticatedUser(1, Role.USER)
        // Alice and Bob already have chat ID 1
        val result = chatService.createChat(ChatCreateDTO(1, 2), alice)

        assertEquals(1, result.chatId)
        rollback()
    }
}