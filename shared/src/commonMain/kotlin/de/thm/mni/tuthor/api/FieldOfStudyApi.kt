package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.types.FieldOfStudy

/**
 * Base interface for field of study api
 */
interface FieldOfStudyApi {
    suspend fun getAllFieldsOfStudy(): List<FieldOfStudy>

}