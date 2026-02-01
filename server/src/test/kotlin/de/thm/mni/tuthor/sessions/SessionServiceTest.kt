package de.thm.mni.tuthor.sessions

import de.thm.mni.tuthor.auth.AuthenticatedUser
import de.thm.mni.tuthor.auth.Role
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.helpers.NotAuthorizedException
import de.thm.mni.tuthor.sessions.models.SessionCreateDTO
import de.thm.mni.tuthor.sessions.models.SessionDomain
import de.thm.mni.tuthor.sessions.models.SessionUpdateDTO
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class SessionServiceTest {

    private val sessionRepo: ISessionRepo = mock()
    private val service = SessionService(sessionRepo)

    private fun sampleSessionDomain() = SessionDomain(
        id = 1,
        userId = 2,
        providerId = 3,
        date = LocalDate(2026, 2, 1),
        start = LocalTime(10, 0),
        end = LocalTime(11, 0),
        series = false

    )

    private fun sampleUser(id: Int = 2, role: Role = Role.USER) = AuthenticatedUser(id, role)

    @Test
    fun getById_returns_session_if_user_authorized() {
        val session = sampleSessionDomain()
        whenever(sessionRepo.getById(1)).thenReturn(session)

        val result = service.getById(1, sampleUser(id = 2))

        assertEquals(1, result.id)
        assertEquals(2, result.userId)
    }

    @Test
    fun getById_throws_if_session_not_found() {
        whenever(sessionRepo.getById(42)).thenReturn(null)

        assertFailsWith<IdNotFoundException> {
            service.getById(42, sampleUser())
        }
    }

    @Test
    fun getById_throws_if_user_not_authorized() {
        val session = sampleSessionDomain()
        whenever(sessionRepo.getById(1)).thenReturn(session)

        val unauthorizedUser = sampleUser(id = 99)

        assertFailsWith<NotAuthorizedException> {
            service.getById(1, unauthorizedUser)
        }
    }

    @Test
    fun create_returns_created_session() {
        val dto = SessionCreateDTO(providerId = 3, date = "2026-02-01", start = "10:00", end = "11:00", series = false)
        whenever(sessionRepo.create(dto)).thenReturn(sampleSessionDomain())

        val result = service.create(dto)

        assertEquals(1, result.id)
        assertEquals(3, result.providerId)
    }

    @Test
    fun update_returns_updated_session_if_authorized() {
        val dto = SessionUpdateDTO(id = 1)
        val existing = sampleSessionDomain()
        whenever(sessionRepo.getById(1)).thenReturn(existing)
        whenever(sessionRepo.update(dto)).thenReturn(existing.copy(series = true))

        val result = service.update(dto, sampleUser(id = 3)) // provider

        assertTrue(result.series)
        verify(sessionRepo).update(dto)
    }

    @Test
    fun update_throws_if_not_authorized() {
        val dto = SessionUpdateDTO(id = 1)
        val existing = sampleSessionDomain()
        whenever(sessionRepo.getById(1)).thenReturn(existing)

        val unauthorizedUser = sampleUser(id = 99)

        assertFailsWith<NotAuthorizedException> {
            service.update(dto, unauthorizedUser)
        }
    }

    @Test
    fun delete_returns_true_if_authorized() {
        val existing = sampleSessionDomain()
        whenever(sessionRepo.getById(1)).thenReturn(existing)
        whenever(sessionRepo.delete(1)).thenReturn(true)

        val result = service.delete(1, sampleUser(id = 3)) // provider

        assertTrue(result)
        verify(sessionRepo).delete(1)
    }

    @Test
    fun delete_throws_if_not_authorized() {
        val existing = sampleSessionDomain()
        whenever(sessionRepo.getById(1)).thenReturn(existing)

        val unauthorizedUser = sampleUser(id = 99)

        assertFailsWith<NotAuthorizedException> {
            service.delete(1, unauthorizedUser)
        }
    }

    @Test
    fun deleteAllForUser_calls_repo() {
        val user = sampleUser(id = 2)
        whenever(sessionRepo.deleteForUser(2)).thenReturn(true)

        val result = service.deleteAllForUser(user)

        assertTrue(result)
        verify(sessionRepo).deleteForUser(2)
    }

    @Test
    fun getFreeForUser_returns_sessions() {
        val sessionList = listOf(sampleSessionDomain())
        whenever(sessionRepo.getFreeForUser(2)).thenReturn(sessionList)

        val result = service.getFreeForUser(2)

        assertEquals(1, result.size)
        assertEquals(1, result[0].id)
    }

    @Test
    fun getAllFromProvider_returns_sessions() {
        val sessionList = listOf(sampleSessionDomain())
        val user = sampleUser(id = 3)
        whenever(sessionRepo.getAllFromProvider(3)).thenReturn(sessionList)

        val result = service.getAllFromProvider(user)

        assertEquals(1, result.size)
        assertEquals(3, result[0].providerId)
    }
}
