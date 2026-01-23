package de.thm.mni.tuthor.testData

import de.thm.mni.tuthor.api.FieldOfStudyApi
import de.thm.mni.tuthor.types.FieldOfStudy

/*
class FakeFieldOfStudyApi : FieldOfStudyApi {
    private val allFieldsofStudy = listOf(
        FieldOfStudy(id = 1, name = "Bachelor Informatik"),
        FieldOfStudy(id = 2, name = "Bachelor Ingenieur-Informatik"),
        FieldOfStudy(id = 3, name = "Master Informatik"),
        FieldOfStudy(id = 4, name = "Bachelor Digital Media Systems")
    )

    override suspend fun getAllFieldsOfStudy(): List<FieldOfStudy> {
        return allFieldsofStudy
    }

    override suspend fun getFieldOfStudyById(id: Int): FieldOfStudy {
        return allFieldsofStudy.find { it.id == id }
            ?: error("Field of study with id=$id not found")
    }

    override suspend fun getFieldsOfStudyById(ids: List<Int>): List<FieldOfStudy> {
        val fieldsOfStudy = allFieldsofStudy.filter { it.id in ids }
        if (fieldsOfStudy.size != ids.size) {
            val missingIds = ids - fieldsOfStudy.map { it.id }
            error("Fields of study with ids $missingIds not found")
        }
        return fieldsOfStudy
    }
}*/