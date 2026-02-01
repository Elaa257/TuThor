package de.thm.mni.tuthor.sessions

import de.thm.mni.tuthor.auth.AuthenticatedUser
import de.thm.mni.tuthor.auth.Role
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.helpers.NotAuthorizedException
import de.thm.mni.tuthor.integrationTestBase.ServiceTestIntegration
import de.thm.mni.tuthor.sessions.models.SessionCreateDTO
import de.thm.mni.tuthor.sessions.models.SessionUpdateDTO
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.test.*

class SessionServiceIntegrationTest : ServiceTestIntegration() {
    private val sessionService = SessionService()

    @Test
    fun getById_AllowsProviderAndUser() = transaction {
        // Seed Session 1: User 5 (Student) and Provider 1 (Tutor)
        val aliceTutor = AuthenticatedUser(1, Role.USER)
        val edwardStudent = AuthenticatedUser(5, Role.USER)
        val stranger = AuthenticatedUser(2, Role.USER)

        // Tutor can see it
        assertNotNull(sessionService.getById(1, aliceTutor))
        // Student can see it
        assertNotNull(sessionService.getById(1, edwardStudent))
        // Stranger cannot
        assertFailsWith<NotAuthorizedException> {
            sessionService.getById(1, stranger)
        }
        rollback()
    }

    @Test
    fun create_PersistsNewSession() = transaction {
        val dto = SessionCreateDTO(
            providerId = 1,
            date = "2026-03-01",
            start = "10:00:00",
            end = "11:00:00",
            series = false
        )
        val session = sessionService.create(dto)

        assertEquals(1, session.providerId)
        assertNull(session.userId) // It's a free slot
        rollback()
    }

    @Test
    fun update_OnlyAllowedByProvider() = transaction {
        // Session 1 is provided by Alice (ID 1)
        val alice = AuthenticatedUser(1, Role.USER)
        val bob = AuthenticatedUser(2, Role.USER)

        val updateDto = SessionUpdateDTO(id = 1, series = true)

        // Alice can update
        val updated = sessionService.update(updateDto, alice)
        assertTrue(updated.series)

        // Bob cannot update Alice's session
        assertFailsWith<NotAuthorizedException> {
            sessionService.update(updateDto, bob)
        }
        rollback()
    }

    @Test
    fun getFreeForUser_ReturnsOnlyUnbookedSlots() = transaction {
        // Alice (ID 1) is a tutor. Let's create a booked and an unbooked session for her.
        sessionService.create(SessionCreateDTO(null, 1, "2026-05-01", "09:00", "10:00", false)) // Free
        sessionService.create(SessionCreateDTO(2, 1, "2026-05-01", "10:00", "11:00", false))    // Booked

        val freeSessions = sessionService.getFreeForUser(1)

        // Should return the new free one + any existing free ones in seed
        assertTrue(freeSessions.all { it.userId == null })
        assertTrue(freeSessions.any { it.start.contains("09:00") })
        rollback()
    }

    @Test
    fun deleteAllForUser_removes_all_provided_sessions() = transaction {
        val alice = AuthenticatedUser(1, Role.USER)

        // Alice has sessions in seed. Let's clear them.
        val success = sessionService.deleteAllForUser(alice)

        assertTrue(success)
        val remaining = sessionService.getAllFromProvider(alice)
        assertTrue(remaining.isEmpty(), "Alice should have no sessions left")
        rollback()
    }

    @Test
    fun delete_non_existent_session_throws_exception() = transaction {
        val alice = AuthenticatedUser(1, Role.USER)

        assertFailsWith<IdNotFoundException> {
            sessionService.delete(9999, alice)
        }
        rollback()
    }

}