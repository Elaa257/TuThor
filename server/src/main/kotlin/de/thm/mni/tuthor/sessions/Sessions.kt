package de.thm.mni.tuthor.sessions

import de.thm.mni.tuthor.user.User
import de.thm.mni.tuthor.user.Users
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass
import org.jetbrains.exposed.v1.datetime.date
import org.jetbrains.exposed.v1.datetime.time


object Sessions : IntIdTable("sessions") {

    val userId = integer("user_id").references(Users.id)
    val providerId = integer("provider_id").references(Users.id)
    val date = date("date")
    val startTime = time("start_time")
    val endTime = time("end_time")

    val free = bool("free").default(true)
    val series = bool("series").default(false)

}
    class Session(id: EntityID<Int>) : IntEntity(id) {

        var user by User referencedOn Sessions.userId
        var provider by User referencedOn Sessions.providerId
        var date by Sessions.date
        var start by Sessions.startTime
        var end by Sessions.endTime
        var free by Sessions.free
        var series by Sessions.series



        companion object : IntEntityClass<Session>(Sessions)

        fun toResponseDTO(): SessionResponseDTO =
            SessionResponseDTO(
                id = id.value,
                userId = user.id.value,
                providerId = provider.id.value,
                date = date,
                start = start,
                end = end,
                free = free,
                series = series
            )
    }

@Serializable
data class SessionResponseDTO(val id : Int, val userId : Int, val providerId : Int, val date : LocalDate,
                              val start : LocalTime, val end : LocalTime,
                              val free : Boolean, val series : Boolean)

@Serializable
data class SessionCreateDTO(val userId : Int, val providerId : Int, val date : LocalDate,
                            val start : LocalTime, val end : LocalTime,
                            val free : Boolean, val series : Boolean)
@Serializable
data class SessionUpdateDTO(val id : Int, val userId : Int?, val providerId : Int?, val date : LocalDate?,
                            val start : LocalTime?, val end : LocalTime?,
                            val free : Boolean?, val series : Boolean?)

