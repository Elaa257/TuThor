package de.thm.mni.tuthor.sessions

import org.jetbrains.exposed.v1.jdbc.transactions.transaction

class SessionService(
    private val sessionRepo: SessionRepo = SessionRepo()
) {

    fun getById(id: Int): SessionResponseDTO {
        return transaction {
            sessionRepo.getById(id).toResponseDTO()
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

    fun update(dto: SessionUpdateDTO): SessionResponseDTO {
        return transaction {
            sessionRepo.update(dto).toResponseDTO()
        }
    }

    fun delete(id: Int): Boolean {
        return transaction {
            sessionRepo.delete(id)
        }
    }
}
