package de.thm.mni.tuthor.sessionrequests


import de.thm.mni.tuthor.auth.AuthenticatedUser
import de.thm.mni.tuthor.auth.Role
import de.thm.mni.tuthor.chat.ChatRepo
import de.thm.mni.tuthor.chat.models.ChatDomain
import de.thm.mni.tuthor.course.models.CourseDomain
import de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudyDomain
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.helpers.NotAllowedException
import de.thm.mni.tuthor.helpers.NotAuthorizedException
import de.thm.mni.tuthor.sessionRequests.ISessionRequestRepo
import de.thm.mni.tuthor.sessionRequests.SessionRequestService
import de.thm.mni.tuthor.sessionRequests.models.*
import de.thm.mni.tuthor.sessions.ISessionRepo
import de.thm.mni.tuthor.sessions.models.SessionDomain
import de.thm.mni.tuthor.skills.models.SkillDomain
import de.thm.mni.tuthor.university.models.UniversityDomain
import de.thm.mni.tuthor.user.basic.models.UserDomain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.format
import kotlinx.datetime.format.FormatStringsInDatetimeFormats
import kotlinx.datetime.format.byUnicodePattern
import org.mockito.Mockito.mock
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import kotlin.test.*

class SessionRequestServiceTest {

    private val requestRepo: ISessionRequestRepo = mock()
    private val sessionRepo: ISessionRepo = mock()
    private val chatRepo: ChatRepo = mock()

    private val service = SessionRequestService(requestRepo, sessionRepo, chatRepo)

    private fun sampleUser(id: Int, role: Role = Role.USER) =
        AuthenticatedUser(id, role)

    private fun sampleUserDomain(id: Int) = UserDomain(
        id = id,
        name = "User$id",
        email = "user$id@test.com",
        university = UniversityDomain(1, "THM"),
        fieldOfStudy = FieldOfStudyDomain(1, "CS"),
        hourlyRate = 20,
        profilePicturePath = null,
        role = "user",
        skills = listOf(SkillDomain(1, "Kotlin")),
        courses = listOf(CourseDomain(1, "OOP"))
    )

    private fun sampleSessionDomain() = SessionDomain(
        id = 1,
        userId = null,
        providerId = 2,
        date = LocalDate(2026, 2, 1),
        start = LocalTime(10, 0),
        end = LocalTime(11, 0),
        series = false
    )

    private fun sampleRequestDomain() = SessionRequestDomain(
        id = 1,
        session = sampleSessionDomain(),
        user = sampleUserDomain(1),
        status = Status.PENDING
    )

    /* ---------------------------------------------------
       findById
       --------------------------------------------------- */

    @Test
    fun findById_returns_request_for_related_user() {
        whenever(requestRepo.getById(1)).thenReturn(sampleRequestDomain())
        whenever(sessionRepo.getById(1)).thenReturn(sampleSessionDomain())

        val result = service.findById(1, sampleUser(1))

        assertEquals(1, result.id)
        assertEquals(Status.PENDING, result.status)
    }

    @Test
    fun findById_throws_if_not_found() {
        whenever(requestRepo.getById(42)).thenReturn(null)

        assertFailsWith<IdNotFoundException> {
            service.findById(42, sampleUser(1))
        }
    }

    @Test
    fun findById_throws_if_not_authorized() {
        whenever(requestRepo.getById(1)).thenReturn(sampleRequestDomain())
        whenever(sessionRepo.getById(1)).thenReturn(sampleSessionDomain())

        assertFailsWith<NotAuthorizedException> {
            service.findById(1, sampleUser(99))
        }
    }

    /* ---------------------------------------------------
       create
       --------------------------------------------------- */

    @OptIn(FormatStringsInDatetimeFormats::class)
    @Test
    fun create_creates_request_and_chat() {
        val dto = SessionRequestCreateDTO(session = 1, user = 1)

        whenever(sessionRepo.getById(1)).thenReturn(sampleSessionDomain())

        val expectedCreate = SessionRequestCreate(
            session = 1,
            user = 1
        )

        whenever(requestRepo.create(expectedCreate))
            .thenReturn(sampleRequestDomain())

        val chat = mock(ChatDomain::class.java)
        doReturn(10).`when`(chat).id

        whenever(chatRepo.getOrCreate(1, 2)).thenReturn(chat)

        val result = service.create(dto, sampleUser(1))

        assertEquals(1, result.sessionRequestResponseDTO.id)
        assertEquals(10, result.chatId)

        val autoMessageText =
            "**Neue Terminanfrage**\n\n" +
                    "Ich möchte gerne den Termin **${
                        sampleSessionDomain().date.format(LocalDate.Format {
                            byUnicodePattern(
                                "dd. MM. yyyy"
                            )
                        })
                    }," +
                    " ${sampleSessionDomain().start} - ${sampleSessionDomain().end}** buchen.\n\n" +
                    "Passt dir dieser Termin?"

        verify(chatRepo).createMessage(
            chatId = 10,
            messageContent = autoMessageText,
            sender = 1,
            sessionRequestId = 1
        )
    }

    @Test
    fun create_throws_if_requesting_for_other_user() {
        val dto = SessionRequestCreateDTO(session = 1, user = 99)
        whenever(sessionRepo.getById(1)).thenReturn(sampleSessionDomain())

        assertFailsWith<NotAuthorizedException> {
            service.create(dto, sampleUser(1))
        }
    }

    @Test
    fun create_throws_if_booking_own_session() {
        val ownSession = sampleSessionDomain().copy(providerId = 1)
        whenever(sessionRepo.getById(1)).thenReturn(ownSession)

        val dto = SessionRequestCreateDTO(session = 1, user = 1)

        assertFailsWith<NotAllowedException> {
            service.create(dto, sampleUser(1))
        }
    }

    @Test
    fun create_throws_if_session_already_booked() {
        val bookedSession = sampleSessionDomain().copy(userId = 5)
        whenever(sessionRepo.getById(1)).thenReturn(bookedSession)

        val dto = SessionRequestCreateDTO(session = 1, user = 1)

        assertFailsWith<NotAllowedException> {
            service.create(dto, sampleUser(1))
        }
    }

    /* ---------------------------------------------------
       update
       --------------------------------------------------- */

    @Test
    fun update_updates_request_if_authorized() {
        val dto = SessionRequestUpdateDTO(id = 1, user = 1)
        val domain = SessionRequestUpdate(id = 1, user = 1)

        whenever(requestRepo.update(domain))
            .thenReturn(sampleRequestDomain())

        val result = service.update(dto, sampleUser(1))

        assertEquals(1, result.id)
    }

    @Test
    fun update_throws_if_not_authorized() {
        val dto = SessionRequestUpdateDTO(id = 1, user = 2)

        assertFailsWith<NotAllowedException> {
            service.update(dto, sampleUser(1))
        }
    }

    /* ---------------------------------------------------
       delete
       --------------------------------------------------- */

    @Test
    fun delete_returns_false_when_request_not_found() {
        whenever(requestRepo.getById(1)).thenReturn(null)

        val result = service.delete(1, sampleUser(1))

        assertFalse(result)
    }

    @Test
    fun delete_deletes_request_if_owner() {
        whenever(requestRepo.getById(1)).thenReturn(sampleRequestDomain())
        whenever(requestRepo.delete(1)).thenReturn(true)

        val result = service.delete(1, sampleUser(1))

        assertTrue(result)
        verify(requestRepo).delete(1)
    }

    @Test
    fun delete_throws_if_not_owner() {
        whenever(requestRepo.getById(1)).thenReturn(sampleRequestDomain())

        assertFailsWith<NotAllowedException> {
            service.delete(1, sampleUser(99))
        }
    }
}
