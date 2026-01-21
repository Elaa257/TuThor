package de.thm.mni.tuthor.testData

import de.thm.mni.tuthor.api.SessionApi
import de.thm.mni.tuthor.dto.CreateSessionDTO
import de.thm.mni.tuthor.types.Session
import de.thm.mni.tuthor.types.SessionsByDate
import kotlinx.coroutines.delay

class FakeSessionApi: SessionApi {

    private var sessionsForTestUser = mutableMapOf(
        "2026-01-19" to mutableListOf(
            Session(
                id = 1,
                userId = 1,
                providerId = 1,
                date = "2026-01-19",
                start = "14:00",
                end = "16:00",
                free = true,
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
            )
        )
    )

    override suspend fun getSessionsForUser(): SessionsByDate {
        delay(300)

        return sessionsForTestUser.mapValues { entry ->
            entry.value.toList()
        }
    }

    override suspend fun getFreeSessions(providerId: Int): Map<String, List<Session>> {
        delay(300)

        return sessionsForTestUser.mapValues { entry ->
            entry.value.toList().filter { session -> session.free }
        }
    }

    override suspend fun createSession(session: CreateSessionDTO): Session {
        delay(300)

        val allSessions = sessionsForTestUser.values.flatten()

        val newId = (allSessions.maxOfOrNull { it.id } ?: 0) + 1

        val createdSession = Session(
            id = newId,
            userId = session.userId,
            providerId = session.providerId,
            date = session.date,
            start = session.start,
            end = session.end,
            free = session.free,
            series = session.series
            )

        val sessionsForDate =
            sessionsForTestUser.getOrPut(session.date) { mutableListOf() }

        sessionsForDate.add(createdSession)

        return createdSession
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

}