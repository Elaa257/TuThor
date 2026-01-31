package de.thm.mni.tuthor.sessionRequests

import de.thm.mni.tuthor.auth.AuthenticatedUser
import de.thm.mni.tuthor.auth.Role
import de.thm.mni.tuthor.chat.ChatRepo
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.helpers.NotAllowedException
import de.thm.mni.tuthor.helpers.NotAuthorizedException
import de.thm.mni.tuthor.sessionRequests.models.SessionCreateRequestResponseDTO
import de.thm.mni.tuthor.sessionRequests.models.SessionRequest
import de.thm.mni.tuthor.sessionRequests.models.SessionRequestCreate
import de.thm.mni.tuthor.sessionRequests.models.SessionRequestCreateDTO
import de.thm.mni.tuthor.sessionRequests.models.SessionRequestDomain
import de.thm.mni.tuthor.sessionRequests.models.SessionRequestResponseDTO
import de.thm.mni.tuthor.sessionRequests.models.SessionRequestUpdate
import de.thm.mni.tuthor.sessionRequests.models.SessionRequestUpdateDTO
import de.thm.mni.tuthor.sessions.SessionRepo
import de.thm.mni.tuthor.sessions.toResponseDTO
import de.thm.mni.tuthor.user.basic.toResponseDTO
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format
import kotlinx.datetime.format.FormatStringsInDatetimeFormats
import kotlinx.datetime.format.byUnicodePattern
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

class SessionRequestService(val sessionRequestRepo : ISessionRequestRepo, val sessionRepo : SessionRepo, val chatRepo: ChatRepo) {
    fun findById(id : Int, user : AuthenticatedUser) : SessionRequestResponseDTO =transaction{
        val response = sessionRequestRepo.getById(id)?.toDTO() ?: throw IdNotFoundException(id, "SessionRequest")
        val session = sessionRepo.getById(response.session.id)
        if (response.user.id != user.id && session!!.providerId != user.id && user.role != Role.ADMIN) {
            throw NotAuthorizedException("User is neither an admin nor related to this resource")
        }
        return@transaction response
    }
    @OptIn(FormatStringsInDatetimeFormats::class)
    fun create(sessionRequestDTO : SessionRequestCreateDTO, user : AuthenticatedUser) : SessionCreateRequestResponseDTO {
        val session = sessionRepo.getById(sessionRequestDTO.session) ?: throw IdNotFoundException(sessionRequestDTO.session, "Session")
        if(sessionRequestDTO.user != user.id && user.role != Role.ADMIN) {throw NotAuthorizedException("User is requesting a session for a different user.")
        }
        if (session.providerId == sessionRequestDTO.user) throw NotAllowedException("Users cannot book sessions from themselves.")
        if(session.userId !=null ) throw NotAllowedException("Session is already Booked")
        val request = sessionRequestRepo.create(sessionRequestDTO.toDomain()).toDTO()
        val otherUser = sessionRepo.getById(request.session.id)!!.providerId //session does exist, otherwise exception would have already been thrown
        val chat = chatRepo.getOrCreate(user.id, otherUser)

        val sessionDate = session.date.format(LocalDate.Format {
            byUnicodePattern("dd. MM. yyyy")
        })

        val autoMessageText =
            "**Neue Terminanfrage**\n\n" +
                    "Ich möchte gerne den Termin **${sessionDate}, ${session.start} - ${session.end}** buchen.\n\n" +
                    "Passt dir dieser Termin?"

        chatRepo.createMessage(chat.id, autoMessageText, user.id)
        return SessionCreateRequestResponseDTO(
            sessionRequestResponseDTO = request,
            chatId = chat.id
        )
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
        return SessionRequestResponseDTO(id = this.id, session = this.session.toResponseDTO(), user = this.user.toResponseDTO(), status = this.status )
    }
    fun SessionRequestCreateDTO.toDomain() : SessionRequestCreate {
        return SessionRequestCreate(this.session, this.user)
    }
    fun SessionRequestUpdateDTO.toDomain() : SessionRequestUpdate {
        return SessionRequestUpdate(this.id,this.session, this.user)
    }
}