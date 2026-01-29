package de.thm.mni.tuthor.testData

import de.thm.mni.tuthor.api.SessionApi
import de.thm.mni.tuthor.dto.SessionCreateDTO
import de.thm.mni.tuthor.dto.SessionResponseDTO
import de.thm.mni.tuthor.dto.SessionUpdateDTO
import de.thm.mni.tuthor.types.Session
import de.thm.mni.tuthor.types.SessionsByDate
import kotlinx.coroutines.delay
import java.time.LocalDate

/*
class FakeSessionApi: SessionApi {

    private var sessionsForTestUser = mutableMapOf(
        "2026-01-19" to mutableListOf(
            Session(
                id = 1,
                userId = null,
                providerId = 1,
                date = "2026-01-19",
                start = "14:00",
                end = "16:00",
                free = true,
                series = false
            ),
            Session(
                id = 2,
                userId = null,
                providerId = 1,
                date = "2026-01-19",
                start = "14:00",
                end = "16:00",
                free = true,
                series = false
            ),
            Session(
                id = 3,
                userId = 42,
                providerId = 1,
                date = "2026-01-19",
                start = "16:30",
                end = "17:30",
                free = false,
                series = false
            )
        ),
        "2026-01-20" to mutableListOf(
            Session(
                id = 2,
                userId = 1,
                providerId = 1,
                date = "2026-01-20",
                start = "10:00",
                end = "12:00",
                free = false,
                series = false
            ),
            Session(
                id = 5,
                userId = null,
                providerId = 1,
                date = "2026-01-20",
                start = "13:00",
                end = "15:00",
                free = true,
                series = false
            ),
            Session(
                id = 6,
                userId = 99,
                providerId = 1,
                date = "2026-01-20",
                start = "15:30",
                end = "17:00",
                free = false,
                series = false
            )
        ),
        "2026-01-21" to mutableListOf(
            Session(
                id = 7,
                userId = null,
                providerId = 1,
                date = "2026-01-21",
                start = "08:00",
                end = "09:30",
                free = true,
                series = false
            ),
            Session(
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
    )

    init {
        var nextId = sessionsForTestUser.values.flatten().maxOf { it.id } + 1
        for (i in 0 until 17) {
            val date = LocalDate.parse("2026-01-22").plusDays(i.toLong()).toString()
            sessionsForTestUser[date] = mutableListOf(
                Session(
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

    override suspend fun getSessionsForUser(): SessionsByDate {
        delay(300)

        return sessionsForTestUser.mapValues { entry ->
            entry.value.toList()
        }
    }

    override suspend fun getFreeSessions(providerId: Int): SessionsByDate {
        delay(300)

        return sessionsForTestUser
            .mapValues { (_, sessions) ->
                sessions.filter { it.free }
            }
            .filterValues { it.isNotEmpty() }
    }

    override suspend fun createSession(dto: SessionCreateDTO): SessionResponseDTO {
        delay(300)

        val allSessions = sessionsForTestUser.values.flatten()

        val newId = (allSessions.maxOfOrNull { it.id } ?: 0) + 1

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

        val sessionsForDate =
            sessionsForTestUser.getOrPut(dto.date) { mutableListOf() }

        sessionsForDate.add(createdSession as Session)

        return createdSession
    }

    override suspend fun bookSession(
        sessionId: Int,
        userId: Int
    ) {
        val entry = sessionsForTestUser.entries
            .firstOrNull { (_, sessions) ->
                sessions.any { it.id == sessionId }
            } ?: return

        val sessions = entry.value

        val index = sessions.indexOfFirst { it.id == sessionId }
        if (index != -1) {
            val oldSession = sessions[index]

            val updatedSession = oldSession.copy(
                free = false,
                userId = userId
            )

            sessions[index] = updatedSession
        }
    }

    override suspend fun updateSession(dto: SessionUpdateDTO): SessionResponseDTO {
        TODO("Not yet implemented")
    }

    override suspend fun deleteSession(sessionId: Int) {
        delay(300)

        val emptyKeys = mutableListOf<String>()

        sessionsForTestUser.forEach { (date, sessions) ->
            sessions.removeAll { it.id == sessionId }
            if (sessions.isEmpty()) {
                emptyKeys.add(date)
            }
        }

        emptyKeys.forEach { date ->
            sessionsForTestUser.remove(date)
        }
    }

    override suspend fun deleteSessionsForDate(date: String) {
        delay(300)
        sessionsForTestUser.remove(date)?.clear()
    }

    override suspend fun deleteSessionsForCurrentUser() {
        sessionsForTestUser = mutableMapOf()
    }

    override suspend fun getSessionById(id: Int): SessionResponseDTO {
        TODO("Not yet implemented")
    }

}*/