package de.thm.mni.tuthor.university

import de.thm.mni.tuthor.templates.DataTable
import de.thm.mni.tuthor.templates.DTO

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable

import org.jetbrains.exposed.v1.dao.IntEntityClass

object Universities : IntIdTable("universities") {
    val name = varchar("name", 128)
}

class University(id: EntityID<Int>) : DataTable(id){
    var name by Universities.name
    companion object : IntEntityClass<University>(Universities)


    override fun toDTO(): UniversityDTO {
        return UniversityDTO(name = name, id = id.value  )
    }
}


@Serializable
@SerialName("UniversityDTO")
data class UniversityDTO(val name: String, val id : Int? = null) : DTO() {
}