package de.thm.mni.tuthor.sessionrequests

import de.thm.mni.tuthor.auth.AuthenticatedUser
import de.thm.mni.tuthor.auth.Role
import de.thm.mni.tuthor.chat.ChatRepo
import de.thm.mni.tuthor.helpers.NotAllowedException
import de.thm.mni.tuthor.helpers.NotAuthorizedException
import de.thm.mni.tuthor.integrationTestBase.ServiceTestIntegration
import de.thm.mni.tuthor.sessionRequests.SessionRequestRepo
import de.thm.mni.tuthor.sessionRequests.SessionRequestService
import de.thm.mni.tuthor.sessionRequests.models.SessionRequestCreateDTO
import de.thm.mni.tuthor.sessions.SessionRepo
import de.thm.mni.tuthor.sessions.models.SessionCreateDTO
import kotlinx.datetime.LocalDate
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.test.*
import kotlin.time.Instant

class SessionRequestServiceIntegrationTest : ServiceTestIntegration() {
    // Injects the real repositories into the service
    private val service = SessionRequestService(SessionRequestRepo(), SessionRepo(), ChatRepo())

    @Test
    fun createSuccessfulRequestTriggersAutoMessage() = transaction {
        // Alice (1) is a tutor. Bob (2) wants to book a session.
        // Let's assume Session 10 is provided by Alice and is free as can be seen in the db.
        val bob = AuthenticatedUser(2, Role.USER)

        val dto = SessionRequestCreateDTO(session = 10, user = 2)

        val result = service.create(dto, bob)

        // Verify request exists
        assertEquals(2, result.sessionRequestResponseDTO.user.id)

        // Verify Side Effect: Auto-message created in chat
        val chatMessages = ChatRepo().getMessages(result.chatId)
        assertTrue(
            chatMessages.any { it.content.contains("Neue Terminanfrage") },
            "An automated message should have been sent to the chat"
        )

        rollback()
    }

    @Test
    fun create_PreventsSelfBooking() = transaction {
        // Alice (1) tries to book her own session (1)
        val alice = AuthenticatedUser(1, Role.USER)
        val dto = SessionRequestCreateDTO(session = 1, user = 1)

        assertFailsWith<NotAllowedException>("Users cannot book sessions from themselves.") {
            service.create(dto, alice)
        }
        rollback()
    }

    @Test
    fun findById_EnforcesStrictPrivacy() = transaction {
        // Suppose Request 1 is between Bob and Alice.
        // Edward (5) should not be able to see it.
        val edward = AuthenticatedUser(5, Role.USER)

        // We need to ensure Request 1 exists first or use a known ID
        assertFails {
            service.findById(1, edward)
        }
        rollback()
    }


    @Test
    fun create_FailsIfSessionIsAlreadyBooked() = transaction {
        // Session 1 is already booked by Edward (User 5) in the seed data
        val bob = AuthenticatedUser(2, Role.USER)
        val dto = SessionRequestCreateDTO(session = 1, user = 2)

        val exception = assertFailsWith<NotAllowedException> {
            service.create(dto, bob)
        }
        assertEquals("Session is already Booked", exception.message)
        rollback()
    }

    @Test
    fun createPreventsUserFromRequestingForSomeoneElse() = transaction {
        val bob = AuthenticatedUser(2, Role.USER)
        // Bob tries to create a request for User 5 (Edward)
        val dto = SessionRequestCreateDTO(session = 10, user = 5)

        assertFailsWith<NotAuthorizedException> {
            service.create(dto, bob)
        }
        rollback()
    }

    @Test
    fun create_UsesExistingChatForSubsequentRequests() = transaction {
        val bob = AuthenticatedUser(2, Role.USER)

        // First request
        val firstResult = service.create(SessionRequestCreateDTO(session = 11, user = 2), bob)
        // Second request for a different session by the same provider
        val secondResult = service.create(SessionRequestCreateDTO(session = 12, user = 2), bob)

        assertEquals(firstResult.chatId, secondResult.chatId, "Both requests should use the same chat ID")
        rollback()
    }
}