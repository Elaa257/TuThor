package de.thm.mni.tuthor.fieldOfStudy

import de.thm.mni.tuthor.helpers.IdNotFoundException
import org.jetbrains.exposed.v1.jdbc.transactions.transaction


class FieldOfStudyService(
    private val fieldOfStudyRepo : FieldOfStudyRepo = FieldOfStudyRepo()
){

    fun getById(id: Int): FieldOfStudyResponseDTO {
        return fieldOfStudyRepo.getById(id)?.toResponseDTO() ?: throw IdNotFoundException(id,"FieldOfStudy")
    }
    fun create(dto: FieldOfStudyCreateDTO): FieldOfStudyResponseDTO {
        return fieldOfStudyRepo.create(dto).toResponseDTO()
    }

    fun findByName(name: String): List<FieldOfStudyResponseDTO> {
        return fieldOfStudyRepo.findByName(name).map{it.toResponseDTO()}
    }
    fun getAll(): List<FieldOfStudyResponseDTO> = transaction {
        fieldOfStudyRepo.getAll().map{it.toResponseDTO()}
    }
    fun update(dto: FieldOfStudyUpdateDTO): FieldOfStudyResponseDTO {

        return fieldOfStudyRepo.update(dto).toResponseDTO()
    }
    fun delete(id : Int) : Boolean{
        return fieldOfStudyRepo.delete(id)
    }

}
