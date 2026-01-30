package de.thm.mni.tuthor.junctionTables

import de.thm.mni.tuthor.sessions.models.Sessions
import de.thm.mni.tuthor.user.basic.models.User
import de.thm.mni.tuthor.user.basic.models.Users
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass

object SessionMembers : IntIdTable("session_members") {
    val user = integer("user_id").references(Users.id, onDelete = ReferenceOption.CASCADE)
    val session = integer("session_id").references(Sessions.id , onDelete = ReferenceOption.CASCADE)
}

class SessionMember(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<SessionMember>(SessionMembers)
    var user by User referencedOn SessionMembers.user
    var session by User referencedOn SessionMembers.session

}