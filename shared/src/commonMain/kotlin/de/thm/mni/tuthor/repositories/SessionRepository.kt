package de.thm.mni.tuthor.repositories

import de.thm.mni.tuthor.api.SessionApi
import de.thm.mni.tuthor.types.Session

class SessionRepository (private val api: SessionApi) {

    suspend fun loadSessions(): Map<String, List<Session>> =
        api.getSessionsForUser()
}