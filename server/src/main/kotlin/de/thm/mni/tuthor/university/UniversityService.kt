package de.thm.mni.tuthor.university

import de.thm.mni.tuthor.helpers.IdNotFoundException
import org.jetbrains.exposed.v1.jdbc.transactions.transaction


class UniversityService(
    private val universityRepo : UniversityRepo = UniversityRepo()
){

    fun getById(id: Int): UniversityResponseDTO {
        return universityRepo.getById(id)?.toResponseDTO() ?: throw IdNotFoundException(id, "University")
    }
    fun create(dto: UniversityCreateDTO): UniversityResponseDTO {
        return universityRepo.create(dto).toResponseDTO()
    }

    fun findByName(name: String): List<UniversityResponseDTO> {
        return universityRepo.findByName(name).map{it.toResponseDTO()}
    }
    fun getAll(): List<UniversityResponseDTO> = transaction{
         universityRepo.getAll().map{it.toResponseDTO()}
    }
    fun update(dto: UniversityUpdateDTO): UniversityResponseDTO {

        return universityRepo.update(dto).toResponseDTO()
    }
    fun delete(id : Int) : Boolean{
        return universityRepo.delete(id)
    }

}
