package de.thm.mni.tuthor.testData

import de.thm.mni.tuthor.api.UniversityApi
import de.thm.mni.tuthor.types.University

class FakeUniApi : UniversityApi {
    private val allUniversities = listOf(
        University(id = 1, name = "Justus-Liebig Universität"),
        University(id = 2, name = "Technische Hochschule Mittelhessen"),
        University(id = 3, name = "Goethe Universität Frankfurt")
    )

    override suspend fun getUniversities(): List<University> {
        return allUniversities
    }

    override suspend fun getUniversityById(id: Int): University {
        return allUniversities.find { it.id == id }
            ?: error("University with id=$id not found")
    }

    override suspend fun getUniversitiesById(ids: List<Int>): List<University> {
        val universities = allUniversities.filter { it.id in ids }
        if (universities.size != ids.size) {
            val missingIds = ids - universities.map { it.id }
            error("Universities with ids $missingIds not found")
        }
        return universities
    }
}