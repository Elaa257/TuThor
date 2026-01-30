package de.thm.mni.tuthor.testData

import de.thm.mni.tuthor.api.SessionApi
import de.thm.mni.tuthor.dto.SessionCreateDTO
import de.thm.mni.tuthor.dto.SessionCreateRequestResponseDTO
import de.thm.mni.tuthor.dto.SessionRequestCreateDTO
import de.thm.mni.tuthor.dto.SessionResponseDTO
import de.thm.mni.tuthor.dto.SessionUpdateDTO
import kotlinx.coroutines.delay
import java.time.LocalDate

class FakeSessionApi: SessionApi {

    private var sessionsForTestUser = mutableListOf(
            SessionResponseDTO(
                id = 1,
                userId = null,
                providerId = 1,
                date = "2026-01-19",
                start = "14:00",
                end = "16:00",
                free = true,
                series = false
            ),
            SessionResponseDTO(
                id = 2,
                userId = null,
                providerId = 1,
                date = "2026-01-19",
                start = "14:00",
                end = "16:00",
                free = true,
                series = false
            ),
            SessionResponseDTO(
                id = 3,
                userId = 42,
                providerId = 1,
                date = "2026-01-19",
                start = "16:30",
                end = "17:30",
                free = false,
                series = false
            ),
            SessionResponseDTO(
                id = 2,
                userId = 1,
                providerId = 1,
                date = "2026-01-20",
                start = "10:00",
                end = "12:00",
                free = false,
                series = false
            ),
            SessionResponseDTO(
                id = 5,
                userId = null,
                providerId = 1,
                date = "2026-01-20",
                start = "13:00",
                end = "15:00",
                free = true,
                series = false
            ),
            SessionResponseDTO(
                id = 6,
                userId = 99,
                providerId = 1,
                date = "2026-01-20",
                start = "15:30",
                end = "17:00",
                free = false,
                series = false
            ),
            SessionResponseDTO(
                id = 7,
                userId = null,
                providerId = 1,
                date = "2026-01-21",
                start = "08:00",
                end = "09:30",
                free = true,
                series = false
            ),
            SessionResponseDTO(
                id = 8,
                userId = null,
                providerId = 1,
                date = "2026-01-21",
                start = "10:00",
                end = "11:30",
                free = true,
                series = false
            )
    )

    init {
        var nextId = sessionsForTestUser.maxOf { it.id } + 1
        for (i in 0 until 17) {
            val date = LocalDate.parse("2026-01-22").plusDays(i.toLong()).toString()
            sessionsForTestUser.add(
                SessionResponseDTO(
                    id = nextId,
                    userId = null,
                    providerId = 1,
                    date = date,
                    start = "10:00",
                    end = "11:00",
                    free = true,
                    series = false
                )
            )
            nextId++
        }
    }

    override suspend fun getSessionsForUser(): List<SessionResponseDTO> {
        delay(300)

        return sessionsForTestUser
    }

    override suspend fun createSession(dto: SessionCreateDTO): SessionResponseDTO {
        delay(300)

        val newId = (sessionsForTestUser.maxOfOrNull { it.id } ?: 0) + 1

        val createdSession = SessionResponseDTO(
            id = newId,
            userId = dto.userId,
            providerId = dto.providerId,
            date = dto.date,
            start = dto.start,
            end = dto.end,
            free = dto.free,
            series = dto.series
            )

        sessionsForTestUser.add(createdSession)

        return createdSession
    }

    override suspend fun bookSession(sessionId: Int, userId: Int) {
        TODO("Not yet implemented")
    }

    override suspend fun updateSession(dto: SessionUpdateDTO): SessionResponseDTO {
        TODO("Not yet implemented")
    }

    override suspend fun deleteSession(id: Int) {
        TODO("Not yet implemented")
    }

    override suspend fun deleteSessionsForDate(date: String) {
        TODO("Not yet implemented")
    }

    override suspend fun deleteSessionsForCurrentUser() {
        TODO("Not yet implemented")
    }

    override suspend fun getSessionById(id: Int): SessionResponseDTO {
        TODO("Not yet implemented")
    }

    override suspend fun createSessionRequest(dto: SessionRequestCreateDTO): SessionCreateRequestResponseDTO {
        TODO("Not yet implemented")
    }

}