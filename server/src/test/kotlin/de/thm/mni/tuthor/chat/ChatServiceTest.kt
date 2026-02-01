package de.thm.mni.tuthor.chat



import de.thm.mni.tuthor.auth.AuthenticatedUser
import de.thm.mni.tuthor.auth.Role
import de.thm.mni.tuthor.chat.models.ChatCreateDTO
import de.thm.mni.tuthor.chat.models.ChatDomain
import de.thm.mni.tuthor.chat.models.ChatOverviewDomain
import de.thm.mni.tuthor.chat.models.MessageDomain
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.helpers.NotAuthorizedException
import de.thm.mni.tuthor.user.basic.IUserRepo
import de.thm.mni.tuthor.user.basic.models.UserDomain
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import kotlin.test.*

class ChatServiceTest {

    private val chatRepo: IChatRepo = mock()
    private val userRepo: IUserRepo = mock()
    private val service = ChatService(chatRepo, userRepo)

    /* =========================
       Test data helpers
       ========================= */

    private fun user(id: Int) =
        AuthenticatedUser(id = id, role = Role.USER)

    private fun sampleUser(id: Int) = UserDomain(
        id = id,
        name = "User$id",
        email = "user$id@test.de",
        university = mock(),
        fieldOfStudy = mock(),
        hourlyRate = null,
        profilePicturePath = null,
        role = "user",
        skills = emptyList(),
        courses = emptyList()
    )

    private fun sampleChat() = ChatDomain(
        id = 1,
        user1 = sampleUser(1),
        user2 = sampleUser(2),
        messages = emptyList()
    )

    private fun sampleMessage() = MessageDomain(
        id = 1,
        sender = 1,
        chat = 1,
        content = "Hello",
        timestamp = mock(),
        isRead = false,
        request = null
    )

    /* =========================
       createChat
       ========================= */

    @Test
    fun createChat_creates_chat_if_user_is_participant() {
        val dto = ChatCreateDTO(user1 = 1, user2 = 2)
        whenever(chatRepo.getOrCreate(1, 2)).thenReturn(sampleChat())

        val result = service.createChat(dto, user(1))

        assertEquals(1, result.chatId)
        verify(chatRepo).getOrCreate(1, 2)
    }

    @Test
    fun createChat_throws_if_user_not_participant() {
        val dto = ChatCreateDTO(user1 = 1, user2 = 2)

        assertFailsWith<NotAuthorizedException> {
            service.createChat(dto, user(99))
        }
    }

    /* =========================
       getChat
       ========================= */

    @Test
    fun getChat_returns_chat_for_member() {
        whenever(chatRepo.getById(1)).thenReturn(sampleChat())

        val result = service.getChat(1, user(1))

        assertEquals(1, result.chat.chatId)
        verify(chatRepo).markChatAsRead(1, 1)
    }

    @Test
    fun getChat_throws_if_not_member() {
        whenever(chatRepo.getById(1)).thenReturn(sampleChat())

        assertFailsWith<NotAuthorizedException> {
            service.getChat(1, user(99))
        }
    }

    @Test
    fun getChat_throws_if_chat_not_found() {
        whenever(chatRepo.getById(1)).thenReturn(null)

        assertFailsWith<IdNotFoundException> {
            service.getChat(1, user(1))
        }
    }

    /* =========================
       deleteChat
       ========================= */

    @Test
    fun deleteChat_deletes_chat_if_member() {
        whenever(chatRepo.getById(1)).thenReturn(sampleChat())

        service.deleteChat(1, user(1))

        verify(chatRepo).delete(1)
    }

    @Test
    fun deleteChat_throws_if_not_member() {
        whenever(chatRepo.getById(1)).thenReturn(sampleChat())

        assertFailsWith<NotAuthorizedException> {
            service.deleteChat(1, user(99))
        }
    }

    /* =========================
       addMessage
       ========================= */

    @Test
    fun addMessage_creates_message_if_member() {
        whenever(chatRepo.getById(1)).thenReturn(sampleChat())
        whenever(
            chatRepo.createMessage(
                chatId = 1,
                messageContent = "Hello",
                sender = 1,
                sessionRequestId = null
            )
        ).thenReturn(sampleMessage())

        val result = service.addMessage("Hello", user(1), 1)

        assertEquals("Hello", result.content)
        assertEquals(1, result.sender)
    }

    @Test
    fun addMessage_throws_if_not_member() {
        whenever(chatRepo.getById(1)).thenReturn(sampleChat())

        assertFailsWith<NotAuthorizedException> {
            service.addMessage("Hello", user(99), 1)
        }
    }

    @Test
    fun addMessage_throws_if_chat_not_found() {
        whenever(chatRepo.getById(1)).thenReturn(null)

        assertFailsWith<IdNotFoundException> {
            service.addMessage("Hello", user(1), 1)
        }
    }

    /* =========================
       getChatMessages
       ========================= */

    @Test
    fun getChatMessages_returns_messages_for_member() {
        whenever(chatRepo.getById(1)).thenReturn(sampleChat())
        whenever(chatRepo.getMessages(1)).thenReturn(listOf(sampleMessage()))

        val result = service.getChatMessages(user(1), 1)

        assertEquals(1, result.size)
        verify(chatRepo).markChatAsRead(1, 1)
    }

    @Test
    fun getChatMessages_throws_if_not_member() {
        whenever(chatRepo.getById(1)).thenReturn(sampleChat())

        assertFailsWith<NotAuthorizedException> {
            service.getChatMessages(user(99), 1)
        }
    }

    /* =========================
       getUserChats
       ========================= */

    @Test
    fun getUserChats_returns_chat_overviews() {
        val overview = ChatOverviewDomain(
            id = 1,
            user1 = 1,
            user2 = 2,
            lastMessage = null
        )

        whenever(chatRepo.getUserChats(1)).thenReturn(listOf(overview))
        whenever(userRepo.getById(2)).thenReturn(sampleUser(2))

        val result = service.getUserChats(user(1))

        assertEquals(1, result.size)
        assertEquals(2, result.first().otherUser.id)
    }

    /* =========================
       userIsInChat
       ========================= */

    @Test
    fun userIsInChat_returns_true_if_member() {
        whenever(chatRepo.getById(1)).thenReturn(sampleChat())

        assertTrue(service.userIsInChat(1, 1))
        assertTrue(service.userIsInChat(1, 2))
    }

    @Test
    fun userIsInChat_returns_false_if_not_member() {
        whenever(chatRepo.getById(1)).thenReturn(sampleChat())

        assertFalse(service.userIsInChat(1, 99))
    }
}
