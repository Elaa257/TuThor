package de.thm.mni.tuthor.testData

import de.thm.mni.tuthor.api.FieldOfStudyApi
import de.thm.mni.tuthor.types.FieldOfStudy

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
}