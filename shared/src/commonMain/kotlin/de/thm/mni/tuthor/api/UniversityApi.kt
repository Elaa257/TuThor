package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.types.University

interface UniversityApi {
    suspend fun getUniversities(): List<University>
    suspend fun getUniversityById(id: Int): University

    suspend fun getUniversitiesById(ids: List<Int>): List<University>
}