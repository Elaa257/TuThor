package de.thm.mni.tuthor.repositories

import de.thm.mni.tuthor.api.UniversityApi
import de.thm.mni.tuthor.types.University

class UniversityRepository(private val api: UniversityApi) {
    /*TODO: use pager?*/
    suspend fun getAllUniversities(): List<University> {
        return api.getUniversities()
    }

    suspend fun getUniversityById(id: Int): University {
        return api.getUniversityById(id)
    }

    suspend fun getUniversitiesById(ids: List<Int>): List<University> {
        return api.getUniversitiesById(ids)
    }
}