package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.types.University

/*TODO: replace?*/
interface UniversityApi {
    suspend fun getUniversities(): List<University>
}