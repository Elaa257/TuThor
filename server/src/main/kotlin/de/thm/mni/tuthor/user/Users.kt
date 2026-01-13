package de.thm.mni.tuthor.user


import de.thm.mni.tuthor.university.Universities
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.dao.IntEntity

import org.jetbrains.exposed.v1.dao.IntEntityClass

object Users : IntIdTable("users") {
    val name = varchar("name", 128)
    val university = integer("university").references(Universities.id) //TODO: Reference to University
}

class User(id: EntityID<Int>) : IntEntity(id) {
    var name by Users.name
    var university by Users.university

    companion object : IntEntityClass<User>(Users)

    fun toResponseDTO(): UserResponseDTO {
        return UserResponseDTO(name = name, university = university,  id = id.value)
    }


}
@Serializable
data class UserResponseDTO(val id : Int, val university : Int, val name : String)
@Serializable
data class UserCreateDTO(val name : String, val university : Int)
@Serializable
data class UserUpdateDTO(val id : Int, val name : String? = null, val university : Int? = null)

