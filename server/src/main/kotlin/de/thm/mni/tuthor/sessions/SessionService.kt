package de.thm.mni.tuthor.sessions

import de.thm.mni.tuthor.auth.AuthenticatedUser
import de.thm.mni.tuthor.auth.Role
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.helpers.NotAuthorizedException
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

class SessionService(
    private val sessionRepo: SessionRepo = SessionRepo()
) {

    fun getById(id: Int, user: AuthenticatedUser): SessionResponseDTO {
         return transaction {
            val session = sessionRepo.getById(id)?.toResponseDTO() ?: throw IdNotFoundException(id,"Session")
             if(session.providerId != user.id && session.userId != user.id && user.role != Role.ADMIN){
                 throw NotAuthorizedException()
             }
             return@transaction session
        }
    }

    fun create(dto: SessionCreateDTO): SessionResponseDTO {
        return transaction {
            sessionRepo.create(dto).toResponseDTO()
        }
    }

    fun getAll(): List<SessionResponseDTO> {
        return transaction {
            sessionRepo.getAll().map { it.toResponseDTO() }
        }
    }

    fun update(dto: SessionUpdateDTO, user : AuthenticatedUser): SessionResponseDTO {
        return transaction {
            val session = sessionRepo.getById(dto.id)?.toResponseDTO()
            if(session != null && session.providerId != user.id &&user.role != Role.ADMIN){ throw NotAuthorizedException("User does not have access to this resource")

            }
            sessionRepo.update(dto).toResponseDTO()
        }
    }

    fun delete(id: Int, user : AuthenticatedUser): Boolean {
        return transaction {

            sessionRepo.delete(id)
        }
    }
    fun deleteAllForUser(user: AuthenticatedUser): Boolean {
        return transaction {
            sessionRepo.deleteForUser(user.id)
        }
    }

    fun getAllFromProvider(user : AuthenticatedUser) : List<SessionResponseDTO>{
        return sessionRepo.getAllFromProvider(user.id)
    }
}
