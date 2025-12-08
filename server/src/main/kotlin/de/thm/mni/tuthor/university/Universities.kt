package de.thm.mni.tuthor.university

import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass

object Universities : IntIdTable("universities") {
    val name = varchar("name", 128)
}

class University(id: EntityID<Int>) : IntEntity(id){
    companion object : IntEntityClass<University>(Universities)
        var name by Universities.name

    fun toDTO(): UniversityDTO {
        return UniversityDTO(id = id.value ,name = name )
    }
}

data class UniversityDTO(val id: Int, val name: String)