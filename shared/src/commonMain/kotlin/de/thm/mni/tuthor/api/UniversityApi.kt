package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.types.University

/**
 * Base interface for university api
 */
interface UniversityApi {
    suspend fun getUniversities(): List<University>
}