package de.thm.mni.tuthor.fieldOfStudy

import kotlin.collections.map


class FieldOfStudyService(
    private val fieldOfStudyRepo : FieldOfStudyRepo = FieldOfStudyRepo()
){

    fun getById(id: Int): FieldOfStudyResponseDTO {
        return fieldOfStudyRepo.getById(id).toResponseDTO()
    }
    fun create(dto: FieldOfStudyCreateDTO): FieldOfStudyResponseDTO {
        return fieldOfStudyRepo.create(dto).toResponseDTO()
    }

    fun findByName(name: String): List<FieldOfStudyResponseDTO> {
        return fieldOfStudyRepo.findByName(name).map{it.toResponseDTO()}
    }
    fun getAll(): List<FieldOfStudyResponseDTO> {
        return fieldOfStudyRepo.getAll().map{it.toResponseDTO()}
    }
    fun update(dto: FieldOfStudyUpdateDTO): FieldOfStudyResponseDTO {

        return fieldOfStudyRepo.update(dto).toResponseDTO()
    }
    fun delete(id : Int) : Boolean{
        return fieldOfStudyRepo.delete(id)
    }

}
