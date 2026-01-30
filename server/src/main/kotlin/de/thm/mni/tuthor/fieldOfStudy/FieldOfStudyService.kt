package de.thm.mni.tuthor.fieldOfStudy

import de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudyCreateDTO
import de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudyDomain
import de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudyResponseDTO
import de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudyUpdateDTO
import de.thm.mni.tuthor.helpers.IdNotFoundException

class FieldOfStudyService(
    private val fieldOfStudyRepo: IFieldOfStudyRepo = FieldOfStudyRepo()
) {

    fun getById(id: Int): FieldOfStudyResponseDTO {
        return fieldOfStudyRepo
            .getById(id)
            ?.toResponseDTO()
            ?: throw IdNotFoundException(id, "FieldOfStudy")
    }

    fun getAll(): List<FieldOfStudyResponseDTO> {
        return fieldOfStudyRepo
            .getAll()
            .map { it.toResponseDTO() }
    }

    fun create(dto: FieldOfStudyCreateDTO): FieldOfStudyResponseDTO {
        return fieldOfStudyRepo
            .create(dto)
            .toResponseDTO()
    }

    fun findByName(name: String): List<FieldOfStudyResponseDTO> {
        return fieldOfStudyRepo
            .findByName(name)
            .map { it.toResponseDTO() }
    }

    fun update(dto: FieldOfStudyUpdateDTO): FieldOfStudyResponseDTO {
        return fieldOfStudyRepo
            .update(dto)
            .toResponseDTO()
    }

    fun delete(id: Int): Boolean {
        return fieldOfStudyRepo.delete(id)
    }
}

fun FieldOfStudyDomain.toResponseDTO(): FieldOfStudyResponseDTO {
    return FieldOfStudyResponseDTO(
        id = id,
        name = name
    )
}
