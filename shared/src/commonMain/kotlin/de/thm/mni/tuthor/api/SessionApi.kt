package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.types.Session

interface SessionApi {

    suspend fun getSessionsById(ids: List<Int>): List<Session>
    suspend fun getSessionsForUser(): Map<String, List<Session>>

}