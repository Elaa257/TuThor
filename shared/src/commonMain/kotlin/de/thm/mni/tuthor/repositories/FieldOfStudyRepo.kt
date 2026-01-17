package de.thm.mni.tuthor.repositories

import de.thm.mni.tuthor.api.FieldOfStudyApi
import de.thm.mni.tuthor.types.FieldOfStudy

class FieldOfStudyRepo(private val api: FieldOfStudyApi) {
    /*TODO: use pager?*/
    suspend fun getAllFieldsOfStudy(): List<FieldOfStudy> {
        return api.getAllFieldsOfStudy()
    }

    suspend fun getFieldOfStudyById(id: Int): FieldOfStudy {
        return api.getFieldOfStudyById(id)
    }

    suspend fun getFieldsOfStudyById(ids: List<Int>): List<FieldOfStudy> {
        return api.getFieldsOfStudyById(ids)
    }
}