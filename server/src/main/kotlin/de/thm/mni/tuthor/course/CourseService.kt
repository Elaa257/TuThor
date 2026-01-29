package de.thm.mni.tuthor.course

import de.thm.mni.tuthor.course.models.CourseCreateDTO
import de.thm.mni.tuthor.course.models.CourseDomain
import de.thm.mni.tuthor.course.models.CourseResponseDTO
import de.thm.mni.tuthor.course.models.CourseUpdateDTO
import de.thm.mni.tuthor.helpers.IdNotFoundException

class CourseService(
    private val repo: ICourseRepo = CourseRepo()
) {

    fun getById(id: Int): CourseResponseDTO {
        return repo
            .getById(id)
            ?.toResponseDTO()
            ?: throw IdNotFoundException(id, "Course")
    }

    fun getAll(): List<CourseResponseDTO> {
        return repo
            .getAll()
            .map { it.toResponseDTO() }
    }

    fun create(dto: CourseCreateDTO): CourseResponseDTO {
        return repo
            .create(dto)
            .toResponseDTO()
    }

    fun findByName(name: String): List<CourseResponseDTO> {
        return repo
            .findByName(name)
            .map { it.toResponseDTO() }
    }

    fun update(dto: CourseUpdateDTO): CourseResponseDTO {
        return repo
            .update(dto)
            .toResponseDTO()
    }

    fun delete(id: Int): Boolean {
        return repo.delete(id)
    }
}

fun CourseDomain.toResponseDTO(): CourseResponseDTO {
    return CourseResponseDTO(
        id = this.id,
        name = this.name
    )
}
