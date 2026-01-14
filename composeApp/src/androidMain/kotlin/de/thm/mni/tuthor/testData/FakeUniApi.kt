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
}