package de.thm.mni.tuthor.repositories

import de.thm.mni.tuthor.api.FieldOfStudyApi
import de.thm.mni.tuthor.types.FieldOfStudy

/**
 * Repository implementation for field-of-study-related API operations.
 *
 * @property api The underlying [FieldOfStudyApi] service for HTTP communication
 */
class FieldOfStudyRepo(private val api: FieldOfStudyApi) {
    suspend fun getAllFieldsOfStudy(): List<FieldOfStudy> {
        return api.getAllFieldsOfStudy()
    }
}