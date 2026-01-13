package de.thm.mni.tuthor.session

import de.thm.mni.tuthor.user.User
import de.thm.mni.tuthor.user.Users
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.core.datetime.*
import kotlinx.datetime.*
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass



object Sessions : IntIdTable("sessions") {

    val userId = integer("user_id").references(Users.id)
    val providerId = integer("provider_id").references(Users.id)


    val free = bool("free").default(true)
    val series = bool("series").default(false)
}

class Session(id: EntityID<Int>) : IntEntity(id) {

    var user by User referencedOn Sessions.userId
    var provider by User referencedOn Sessions.providerId


    var free by Sessions.free
    var series by Sessions.series

    companion object : IntEntityClass<Session>(Sessions)

    fun toResponseDTO(): SessionResponseDTO =
        SessionResponseDTO(
            id = id.value,
            userId = user.id.value,
            providerId = provider.id.value,
            free = free,
            series = series
        )
}
data class SessionResponseDTO(val id : Int, val userId : Int, val providerId : Int, val free : Boolean, val series : Boolean)
