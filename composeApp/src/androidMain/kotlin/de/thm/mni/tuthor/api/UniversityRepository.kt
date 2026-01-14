package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.types.University

class UniversityRepository(private val api: UniversityApi) {
    /*TODO: use pager?*/
    suspend fun getAllUniversities(): List<University> {
        return api.getUniversities()
    }
}