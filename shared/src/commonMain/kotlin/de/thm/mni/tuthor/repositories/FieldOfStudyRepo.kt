package de.thm.mni.tuthor.repositories

import de.thm.mni.tuthor.api.FieldOfStudyApi
import de.thm.mni.tuthor.types.FieldOfStudy

class FieldOfStudyRepo(private val api: FieldOfStudyApi) {
    /*TODO: use pager?*/
    suspend fun getAllFieldsOfStudy(): List<FieldOfStudy> {
        return api.getFieldsOfStudy()
    }
}