package de.thm.mni.tuthor.university.models



import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.dao.IntEntity

import org.jetbrains.exposed.v1.dao.IntEntityClass

object Universities : IntIdTable("universities") {
    val name = varchar("name", 128).uniqueIndex()
}

class University(id: EntityID<Int>) : IntEntity(id) {
    var name by Universities.name

    companion object : IntEntityClass<University>(Universities)

    fun toResponseDTO(): UniversityResponseDTO {
        return UniversityResponseDTO(name = name, id = id.value)
    }
}
data class UniversityDomain(val id : Int, val name: String)

