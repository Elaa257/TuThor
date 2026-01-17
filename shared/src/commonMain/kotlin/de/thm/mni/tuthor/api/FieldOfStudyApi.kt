package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.types.FieldOfStudy

interface FieldOfStudyApi {
    suspend fun getAllFieldsOfStudy(): List<FieldOfStudy>
    suspend fun getFieldOfStudyById(id: Int): FieldOfStudy

    suspend fun getFieldsOfStudyById(ids: List<Int>): List<FieldOfStudy>

}