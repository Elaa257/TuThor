package de.thm.mni.tuthor.repositories

import de.thm.mni.tuthor.api.UniversityApi
import de.thm.mni.tuthor.types.University

/**
 * Repository implementation for university-related API operations.
 *
 * @property api The underlying [UniversityApi] service for HTTP communication
 */
class UniversityRepository(private val api: UniversityApi) {
    suspend fun getAllUniversities(): List<University> {
        return api.getUniversities()
    }
}