package de.thm.mni.tuthor.course

import de.thm.mni.tuthor.course.models.*
import de.thm.mni.tuthor.helpers.IdNotFoundException
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.like
import org.jetbrains.exposed.v1.core.lowerCase
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

interface ICourseRepo {
    fun create(dto: CourseCreateDTO): CourseDomain
    fun getById(id: Int): CourseDomain?
    fun getAll(): List<CourseDomain>
    fun findByName(name: String): List<CourseDomain>
    fun update(dto: CourseUpdateDTO): CourseDomain
    fun delete(id: Int): Boolean
}

class CourseRepo : ICourseRepo {

    override fun create(dto: CourseCreateDTO): CourseDomain = transaction {
        Course.new {
            name = dto.name
        }.toDomain()
    }

    override fun getById(id: Int): CourseDomain? = transaction {
        Course.findById(id)?.toDomain()
    }

    override fun getAll(): List<CourseDomain> = transaction {
        Course.all()
            .orderBy(Courses.id to SortOrder.ASC)
            .map { it.toDomain() }
    }

    override fun findByName(name: String): List<CourseDomain> = transaction {
        Course.find {
            Courses.name.lowerCase() like "%${name.lowercase()}%"
        }
            .orderBy(Courses.id to SortOrder.ASC)
            .map { it.toDomain() }
    }

    override fun update(dto: CourseUpdateDTO): CourseDomain = transaction {
        Course.findByIdAndUpdate(dto.id) {
            it.name = dto.name ?: it.name
        }?.toDomain() ?: throw IdNotFoundException(dto.id, "Course")
    }

    override fun delete(id: Int): Boolean = transaction {
        Course.findById(id)?.let {
            it.delete()
            true
        } ?: false
    }

}

fun Course.toDomain(): CourseDomain {
    return CourseDomain(
        id = id.value,
        name = name
    )
}
