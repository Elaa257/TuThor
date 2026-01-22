package de.thm.mni.tuthor.repositories

import de.thm.mni.tuthor.api.FieldOfStudyApi
import de.thm.mni.tuthor.types.FieldOfStudy

class FieldOfStudyRepo(private val api: FieldOfStudyApi) {
    suspend fun getAllFieldsOfStudy(): List<FieldOfStudy> {
        return api.getAllFieldsOfStudy()
    }

    suspend fun getFieldsOfStudyById(ids: List<Int>): List<FieldOfStudy> {
        return api.getFieldsOfStudyById(ids)
    }
}