package de.thm.mni.tuthor.sessions

import kotlin.collections.map


class SessionService(
    private val sessionRepo : SessionRepo = SessionRepo()
){

    fun getById(id: Int): SessionResponseDTO {
        return sessionRepo.getById(id).toResponseDTO()
    }
    fun create(dto: SessionCreateDTO): SessionResponseDTO {
        return sessionRepo.create(dto).toResponseDTO()
    }


    fun getAll(): List<SessionResponseDTO> {
        return sessionRepo.getAll().map{it.toResponseDTO()}
    }
    fun update(dto: SessionUpdateDTO): SessionResponseDTO {

        return sessionRepo.update(dto).toResponseDTO()
    }
    fun delete(id : Int) : Boolean{
        return sessionRepo.delete(id)
    }

}
