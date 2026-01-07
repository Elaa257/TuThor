package de.thm.mni.tuthor.university



import kotlinx.serialization.Serializable
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.dao.IntEntity

import org.jetbrains.exposed.v1.dao.IntEntityClass

object Universities : IntIdTable("universities") {
    val name = varchar("name", 128).uniqueIndex("University_name")
}

class University(id: EntityID<Int>) : IntEntity(id) {
    var name by Universities.name

    companion object : IntEntityClass<University>(Universities)

    fun toResponseDTO(): UniversityResponseDTO {
        return UniversityResponseDTO(name = name, id = id.value)
    }


}
@Serializable
data class UniversityResponseDTO(val id : Int, val name : String)
@Serializable
data class UniversityCreateDTO(val name : String)
@Serializable
data class UniversityUpdateDTO(val id : Int, val name : String?)

