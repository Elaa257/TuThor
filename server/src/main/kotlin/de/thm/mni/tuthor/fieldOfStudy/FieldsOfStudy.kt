package de.thm.mni.tuthor.fieldOfStudy



import kotlinx.serialization.Serializable
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.dao.IntEntity

import org.jetbrains.exposed.v1.dao.IntEntityClass

object FieldsOfStudy : IntIdTable("fields_of_studies") { //TODO: Decide how field of study relates to university
    val name = varchar("name", 128).uniqueIndex()
}

class FieldOfStudy(id: EntityID<Int>) : IntEntity(id) {
    var name by FieldsOfStudy.name

    companion object : IntEntityClass<FieldOfStudy>(FieldsOfStudy)

    fun toResponseDTO(): FieldOfStudyResponseDTO {
        return FieldOfStudyResponseDTO(name = name, id = id.value)
    }


}
@Serializable
data class FieldOfStudyResponseDTO(val id : Int, val name : String)
@Serializable
data class FieldOfStudyCreateDTO(val name : String)
@Serializable
data class FieldOfStudyUpdateDTO(val id : Int, val name : String? = null)

