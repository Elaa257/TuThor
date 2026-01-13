package de.thm.mni.tuthor.course
import de.thm.mni.tuthor.templates.IdNotFoundException
import de.thm.mni.tuthor.templates.Repository
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.like
import org.jetbrains.exposed.v1.core.lowerCase
import org.jetbrains.exposed.v1.jdbc.transactions.transaction


class CourseRepo : Repository<Course>{
    override val entityClass = Course
    override val entityName: String = "Course"

    fun create(dto : CourseCreateDTO): Course {
             return transaction { Course.new { name = dto.name } }

    }

    fun findByName(name : String) : List<Course>{
       return transaction { Course.find { Courses.name.lowerCase() like "%$name%".lowercase() }
           .orderBy(Courses.id to SortOrder.ASC)
           .toList() }
    }

     fun update(dto: CourseUpdateDTO): Course {


        return transaction{ Course.findByIdAndUpdate(dto.id) {
            it.name = dto.name ?: it.name }?:throw IdNotFoundException(dto.id, entityName)
        }
    }
}