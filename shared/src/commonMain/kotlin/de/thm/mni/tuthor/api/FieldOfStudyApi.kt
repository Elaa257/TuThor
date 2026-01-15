package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.types.FieldOfStudy

/*TODO: replace?*/
interface FieldOfStudyApi {
    suspend fun getFieldsOfStudy(): List<FieldOfStudy>
}