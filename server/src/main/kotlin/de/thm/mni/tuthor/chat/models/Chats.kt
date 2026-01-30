package de.thm.mni.tuthor.chat.models

import de.thm.mni.tuthor.user.basic.models.User
import de.thm.mni.tuthor.user.basic.models.UserDomain
import de.thm.mni.tuthor.user.basic.models.Users
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass
import org.jetbrains.exposed.v1.dao.load

object Chats : IntIdTable("chats") {
    val user1 = reference("user1", Users.id)
    val user2 = reference("user2", Users.id)
}

class Chat(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<Chat>(Chats)
    var user1 by User referencedOn Chats.user1
    var user2 by User referencedOn Chats.user2
    val messages by Message referrersOn Messages.chatId
}
data class ChatDomain(val id : Int, val user1 : UserDomain, val user2 : UserDomain, val messages : List<MessageDomain>)
data class ChatOverviewDomain(val id : Int, val user1 : Int, val user2 : Int, val lastMessage : MessageDomain?)