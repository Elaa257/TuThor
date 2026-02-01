package de.thm.mni.tuthor.university

import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.university.models.UniversityCreateDTO
import de.thm.mni.tuthor.university.models.UniversityDomain
import de.thm.mni.tuthor.university.models.UniversityResponseDTO
import de.thm.mni.tuthor.university.models.UniversityUpdateDTO

class UniversityService(
    private val universityRepo: IUniversityRepo = UniversityRepo()
) {

    fun getById(id: Int): UniversityResponseDTO {
        return universityRepo
            .getById(id)
            ?.toResponseDTO()
            ?: throw IdNotFoundException(id, "University")
    }

    fun getAll(): List<UniversityResponseDTO> {
        return universityRepo
            .getAll()
            .map { it.toResponseDTO() }
    }

    fun create(dto: UniversityCreateDTO): UniversityResponseDTO {
        return universityRepo
            .create(dto)
            .toResponseDTO()
    }

    fun findByName(name: String): List<UniversityResponseDTO> {
        return universityRepo
            .findByName(name)
            .map { it.toResponseDTO() }
    }

    fun update(dto: UniversityUpdateDTO): UniversityResponseDTO {
        return universityRepo
            .update(dto)
            .toResponseDTO()
    }

    fun delete(id: Int): Boolean {
        return universityRepo.delete(id)
    }
}

fun UniversityDomain.toResponseDTO(): UniversityResponseDTO {
    return UniversityResponseDTO(
        id = this.id,
        name = this.name
    )
}
