package de.thm.mni.tuthor.user


import de.thm.mni.tuthor.helpers.HashingUtils
import de.thm.mni.tuthor.university.Universities
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.dao.IntEntity

import org.jetbrains.exposed.v1.dao.IntEntityClass

object Users : IntIdTable("users") {
    val name = varchar("name", 128)
    val university = integer("university").references(Universities.id) //TODO: Reference to University
    val email = varchar("email", 255)
    val passwordHash = varchar("password_hash", 64)
    val role = varchar("role", 255)
        .default("user")
        .check("chk_role_valid") { it inList listOf("admin", "user") }

}

class User(id: EntityID<Int>) : IntEntity(id) {
    var name by Users.name
    var university by Users.university
    var email by Users.email
    var passwordHash by Users.passwordHash
    var role by Users.role

    companion object : IntEntityClass<User>(Users)

    fun toResponseDTO(): UserResponseDTO {
        return UserResponseDTO(name = name, university = university,  id = id.value, email = email)
    }


}
@Serializable
data class UserResponseDTO(val id : Int, val university : Int, val name : String, val email : String)
@Serializable
data class UserCreateDTO(val name : String, val university : Int, val email : String, val password : String){
    fun hashPassword(): UserCreateDTO{
        return UserCreateDTO(this.name, this.university, this.email, HashingUtils.hashPW(this.password))

    }
}
data class UserCreateAdminDTO(val email : String, val password : String)

@Serializable
data class UserUpdateDTO(val id : Int, val name : String? = null, val university : Int? = null)

