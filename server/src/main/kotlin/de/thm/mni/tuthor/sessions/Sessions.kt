package de.thm.mni.tuthor.sessions

import de.thm.mni.tuthor.user.basic.models.User
import de.thm.mni.tuthor.user.basic.models.Users
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass
import org.jetbrains.exposed.v1.datetime.date
import org.jetbrains.exposed.v1.datetime.time


object Sessions : IntIdTable("sessions") {

    val userId = optReference("user_id", Users)
    val providerId = reference ("provider_id", Users)
    val date = date("date")
    val startTime = time("start_time")
    val endTime = time("end_time")

    val series = bool("series").default(false)

}

class Session(id: EntityID<Int>) : IntEntity(id) {

    var user by User optionalReferencedOn Sessions.userId
    var provider by User referencedOn Sessions.providerId
    var date by Sessions.date

    var start by Sessions.startTime
    var end by Sessions.endTime
    var series by Sessions.series


    companion object : IntEntityClass<Session>(Sessions)

    fun toResponseDTO(): SessionResponseDTO =
        SessionResponseDTO(
            id = id.value,
            userId = user?.id?.value,
            providerId = provider.id.value,
            date = date.toString(),
            start = start.toString(),
            end = end.toString(),
            series = series
        )
}

@Serializable
data class SessionResponseDTO(
    val id: Int, val userId: Int?, val providerId: Int, val date: String,
    val start: String, val end: String,
    val series: Boolean
)

@Serializable
data class SessionCreateDTO(
    val userId: Int? = null, val providerId: Int, val date: String,
    val start: String, val end: String,
    val free: Boolean, val series: Boolean
)

@Serializable
data class SessionUpdateDTO(
    val id: Int, val userId: Int? = null, val providerId: Int? = null, val date: String? = null,
    val start: String? = null, val end: String? = null,
    val series: Boolean? = null, val sessionRequest : Int? = null,
    val accepted: Boolean? = null
)

