package de.thm.mni.tuthor.chat

import de.thm.mni.tuthor.auth.AuthenticatedUser
import de.thm.mni.tuthor.auth.Role
import de.thm.mni.tuthor.chat.models.ChatCreateDTO
import de.thm.mni.tuthor.chat.models.Message
import de.thm.mni.tuthor.chat.models.Messages
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.helpers.NotAuthorizedException
import de.thm.mni.tuthor.integrationTestBase.ServiceTestIntegration
import org.jetbrains.exposed.v1.core.eq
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
        assertTrue(chatFullView.chat.messages.isNotEmpty())
        rollback()
    }

    @Test
    fun getChat_ReturnsCorrectOtherUser_BobPerspective() = transaction {
        // Bob (ID 2) looks at the same chat
        val bob = AuthenticatedUser(2, Role.USER)
        val chatFullView = chatService.getChat(1, bob)

        assertEquals(1, chatFullView.otherUser.id)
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

    @Test
    fun getChatMarksOtherUsersMessagesAsRead() = transaction {
        val bob = AuthenticatedUser(2, Role.USER) // Bob is reading Alice's messages

        // In seed, Chat 1 has messages from Alice (ID 1) to Bob (ID 2)
        chatService.getChat(1, bob)

        val messages = chatService.getChatMessages(bob, 1)
        // All messages where sender != 2 should now be isRead = true
        assertTrue(messages.filter { it.sender != 2 }.all { it.isRead })
        rollback()
    }

    @Test
    fun getUserChatsIsSortedByNewestMessage() = transaction {
        val alice = AuthenticatedUser(1, Role.USER)

        // Add a very new message to Chat 2 (Alice & Diana)
        chatService.addMessage("Latest News", alice, 2)

        val summaries = chatService.getUserChats(alice)

        // Chat 2 should now be the first in the list
        assertEquals(2, summaries.first().chatId)
        assertEquals("Latest News", summaries.first().lastMessage?.content)
        rollback()
    }

    @Test
    fun deleteChat_RemovesAllAssociatedMessages() = transaction {
        val alice = AuthenticatedUser(1, Role.USER)

        chatService.deleteChat(1, alice)

        // Verify chat is gone
        assertFailsWith<IdNotFoundException> { chatService.getChat(1, alice) }

        // Verify messages are gone from DB (using DSL since service will now fail)
        val messageCount = Message.find { Messages.chatId eq 1 }.count()
        assertEquals(0, messageCount)
        rollback()
    }

    @Test
    fun createChatWithSelfThrowsException() = transaction {
        val alice = AuthenticatedUser(1, Role.USER)

        // Depending on your preference, this should either fail or be blocked
        // If you haven't implemented a check, this test will help you decide!
        assertFails {
            chatService.createChat(ChatCreateDTO(1, 1), alice)
        }
        rollback()
    }
}