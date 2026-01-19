package de.thm.mni.tuthor.testData

import de.thm.mni.tuthor.api.SessionApi
import de.thm.mni.tuthor.types.Session
import kotlinx.coroutines.delay
import kotlin.Int

class FakeSessionApi: SessionApi {

    private var sessionsForTestUser = listOf(
        Session(
            id = 1,
            providerId = 1,
            date = "20.3.2026",
            start = "10:00:00",
            end = "12:00:00",
            free = true,
            series = false
        )
    )

    override suspend fun getSessionsById(ids: List<Int>): List<Session> {
        val sessions = sessionsForTestUser.filter { it.id in ids }
        if (sessions.size != ids.size) {
            val missingIds = ids - sessions.map { it.id }
            error("Modules with ids $missingIds not found")
        }
        return sessions
    }

    override suspend fun getSessionsForUser(): Map<String, List<Session>> {
        delay(300)
        return mapOf(
            "2026-01-19" to listOf(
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
            "2026-01-20" to listOf(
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
    }
}