package de.thm.mni.tuthor.sessionRequests.models

import de.thm.mni.tuthor.sessions.Session
import de.thm.mni.tuthor.sessions.SessionResponseDTO
import de.thm.mni.tuthor.sessions.Sessions
import de.thm.mni.tuthor.user.User
import de.thm.mni.tuthor.user.UserResponseDTO
import de.thm.mni.tuthor.user.Users
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass


private const val STATUS_LENGTH = 8
object SessionRequests : IntIdTable() {
    val session = reference("session", Sessions, ReferenceOption.CASCADE)
    val user = reference("user_id", Users, onDelete = ReferenceOption.CASCADE)
    val status  = enumerationByName("status", STATUS_LENGTH , Status::class)
}

class SessionRequest(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<SessionRequest>(SessionRequests)
    var user by User referencedOn SessionRequests.user
    var session by Session referencedOn SessionRequests.session
    var status by SessionRequests.status
}

enum class Status {
    PENDING,
    ACCEPTED,
    REJECTED
}

