package de.thm.mni.tuthor.course

import de.thm.mni.tuthor.helpers.IdNotFoundException
import org.jetbrains.exposed.v1.jdbc.transactions.transaction


class CourseService(
    private val repo : CourseRepo = CourseRepo()
){

    fun getById(id: Int): CourseResponseDTO {
        return repo.getById(id)?.toResponseDTO() ?: throw IdNotFoundException(id,"Course")
    }
    fun create(dto: CourseCreateDTO): CourseResponseDTO {
        return repo.create(dto).toResponseDTO()
    }

    fun findByName(name: String): List<CourseResponseDTO> {
        return repo.findByName(name).map{it.toResponseDTO()}
    }
    fun getAll(): List<CourseResponseDTO> = transaction {
        repo.getAll().map{it.toResponseDTO()}
    }
    fun update(dto: CourseUpdateDTO): CourseResponseDTO {

        return repo.update(dto).toResponseDTO()
    }
    fun delete(id : Int) : Boolean{
        return repo.delete(id)
    }

}
