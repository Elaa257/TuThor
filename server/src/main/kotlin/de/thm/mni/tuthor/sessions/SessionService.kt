package de.thm.mni.tuthor.sessions

import de.thm.mni.tuthor.auth.AuthenticatedUser
import de.thm.mni.tuthor.auth.Role
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.helpers.NotAuthorizedException
import de.thm.mni.tuthor.sessions.models.SessionCreateDTO
import de.thm.mni.tuthor.sessions.models.SessionDomain
import de.thm.mni.tuthor.sessions.models.SessionResponseDTO
import de.thm.mni.tuthor.sessions.models.SessionUpdateDTO

class SessionService(
    private val sessionRepo: ISessionRepo = SessionRepo()
) {

    fun getById(id: Int, user: AuthenticatedUser): SessionResponseDTO {
        val session = sessionRepo.getById(id)
            ?: throw IdNotFoundException(id, "Session")

        if (
            session.providerId != user.id &&
            session.userId != user.id &&
            user.role != Role.ADMIN
        ) {
            throw NotAuthorizedException()
        }

        return session.toResponseDTO()
    }

    fun create(dto: SessionCreateDTO): SessionResponseDTO {
        return sessionRepo.create(dto).toResponseDTO()
    }

    fun update(dto: SessionUpdateDTO, user: AuthenticatedUser): SessionResponseDTO {
        val existing = sessionRepo.getById(dto.id)
            ?: throw IdNotFoundException(dto.id, "Session")

        if (existing.providerId != user.id && user.role != Role.ADMIN) {
            throw NotAuthorizedException("User does not have access to this resource")
        }

        return sessionRepo.update(dto).toResponseDTO()
    }

    fun delete(id: Int, user: AuthenticatedUser): Boolean {
        val existing = sessionRepo.getById(id)
            ?: throw IdNotFoundException(id, "Session")

        if (existing.providerId != user.id && user.role != Role.ADMIN) {
            throw NotAuthorizedException("User does not have access to this resource")
        }

        return sessionRepo.delete(id)
    }

    fun deleteAllForUser(user: AuthenticatedUser): Boolean {
            return sessionRepo.deleteForUser(user.id)

    }

    fun getFreeForUser(userId: Int): List<SessionResponseDTO> {
        return sessionRepo
            .getFreeForUser(userId)
            .map { it.toResponseDTO() }
    }

    fun getAllFromProvider(user: AuthenticatedUser): List<SessionResponseDTO> {
        return sessionRepo
            .getAllFromProvider(user.id)
            .map { it.toResponseDTO() }
    }
}

fun SessionDomain.toResponseDTO(): SessionResponseDTO {
    return SessionResponseDTO(
        id = id,
        providerId = providerId,
        userId = userId,
        date = date.toString(),
        start = start.toString(),
        end = end.toString(),
        series = series
    )
}
