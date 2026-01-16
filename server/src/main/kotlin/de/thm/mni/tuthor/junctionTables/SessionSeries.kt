package de.thm.mni.tuthor.junctionTables

import de.thm.mni.tuthor.sessions.Sessions
import de.thm.mni.tuthor.user.User
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass
import org.jetbrains.exposed.v1.datetime.date
import org.jetbrains.exposed.v1.datetime.datetime

object SessionSeriesTable : IntIdTable("session_series") {
    val session = integer("session_id").references(Sessions.id)
    val recurrencePattern = enumerationByName<RecurrencePattern>("recurrence_pattern", 255)
    val endDate = date("end_date")

}

enum class RecurrencePattern(val patternName: String) {
    DAILY("daily"),
    WEEKLY("weekly"),
    MONTHLY("monthly"),
    YEARLY("yearly")
}

class SessionSeries(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<SessionSeries>(SessionSeriesTable)
    var user by User referencedOn SessionMembers.user
    var session by User referencedOn SessionMembers.session

}

