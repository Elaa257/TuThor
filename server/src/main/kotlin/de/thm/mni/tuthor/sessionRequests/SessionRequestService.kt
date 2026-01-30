package de.thm.mni.tuthor.sessionRequests

import de.thm.mni.tuthor.auth.AuthenticatedUser
import de.thm.mni.tuthor.auth.Role
import de.thm.mni.tuthor.chat.ChatCreateDTO
import de.thm.mni.tuthor.chat.ChatService
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.helpers.NotAllowedException
import de.thm.mni.tuthor.helpers.NotAuthorizedException
import de.thm.mni.tuthor.messages.MessageResponseDTO
import de.thm.mni.tuthor.sessionRequests.models.SessionCreateRequestResponseDTO
import de.thm.mni.tuthor.sessionRequests.models.SessionRequestCreate
import de.thm.mni.tuthor.sessionRequests.models.SessionRequestCreateDTO
import de.thm.mni.tuthor.sessionRequests.models.SessionRequestDomain
import de.thm.mni.tuthor.sessionRequests.models.SessionRequestResponseDTO
import de.thm.mni.tuthor.sessionRequests.models.SessionRequestUpdate
import de.thm.mni.tuthor.sessionRequests.models.SessionRequestUpdateDTO
import de.thm.mni.tuthor.sessions.SessionRepo
import de.thm.mni.tuthor.user.basic.toResponseDTO
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format
import kotlinx.datetime.format.byUnicodePattern
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

class SessionRequestService(val sessionRequestRepo : ISessionRequestRepo, val sessionRepo : SessionRepo) {

    val chatService = ChatService()
    fun findById(id : Int, user : AuthenticatedUser) : SessionRequestResponseDTO =transaction{
        val response = sessionRequestRepo.getById(id)?.toDTO() ?: throw IdNotFoundException(id, "SessionRequest")
        val session = sessionRepo.getById(response.session.id)
        if (response.user.id != user.id && session!!.provider.id.value != user.id && user.role != Role.ADMIN) {
            throw NotAuthorizedException("User is neither an admin nor related to this resource")
        }
        return@transaction response
    }

    suspend fun create(sessionRequestDTO : SessionRequestCreateDTO, user : AuthenticatedUser) : SessionCreateRequestResponseDTO {
        var createdMessage: MessageResponseDTO? = null
        var chatId: Int? = null
        val response = transaction {
            val session = sessionRepo.getById(sessionRequestDTO.session) ?: throw IdNotFoundException(sessionRequestDTO.session, "Session")
            if(sessionRequestDTO.user != user.id && user.role != Role.ADMIN) {throw NotAuthorizedException("User is requesting a session for a different user.")
            }
            if (session.provider.id.value == sessionRequestDTO.user) throw NotAllowedException("Users cannot book sessions from themselves.")
            if(session.user !=null ) throw NotAllowedException("Session is already Booked")

            val sessionRequest = sessionRequestRepo.create(sessionRequestDTO.toDomain())

            val requesterId = sessionRequestDTO.user
            val providerId = session.provider.id.value

            val chat = chatService.createChat(ChatCreateDTO(requesterId, providerId), user)
            chatId = chat.chatId

            val sessionDate = session.date.format(LocalDate.Format {
                byUnicodePattern("dd. MM. yyyy")
            })

            val autoMessageText =
                "**Neue Terminanfrage**\n\n" +
                        "Ich möchte gerne den Termin **${sessionDate}, ${session.start} - ${session.end}** buchen.\n\n" +
                        "Passt dir dieser Termin?"

            val message = chatService.addMessage(autoMessageText, user, chat.chatId, isRequestMessage = true)

            createdMessage = message
            sessionRequest.toDTO()
        }

        createdMessage?.let { msg ->
            val chatId = msg.chatId
            chatService.broadcast(chatId, msg)
            chatService.broadcastChatOverviewUpdate(user, chatId, msg)
        }

        return SessionCreateRequestResponseDTO(response, chatId!!)
    }

    fun update(dto : SessionRequestUpdateDTO, user : AuthenticatedUser) : SessionRequestResponseDTO =transaction{
        if (user.id != dto.user && user.role != Role.ADMIN) throw NotAllowedException("User is neither an admin nor related to this resource.")
        return@transaction sessionRequestRepo.update(dto.toDomain()).toDTO()
    }
    fun delete(id : Int, user : AuthenticatedUser) : Boolean =transaction {
        val request = sessionRequestRepo.getById(id) ?: return@transaction true
        if (user.id != request.user.id && user.role != Role.ADMIN) throw NotAllowedException("Users can only delete their own requests.")
    return@transaction sessionRequestRepo.delete(id)
    }

    fun SessionRequestDomain.toDTO(): SessionRequestResponseDTO{
        return SessionRequestResponseDTO(id = this.id, session = this.session, user = this.user.toResponseDTO(), status = this.status )
    }
    fun SessionRequestCreateDTO.toDomain() : SessionRequestCreate {
        return SessionRequestCreate(this.session, this.user)
    }
    fun SessionRequestUpdateDTO.toDomain() : SessionRequestUpdate {
        return SessionRequestUpdate(this.id,this.session, this.user)
    }
}