package de.thm.mni.tuthor.course



import kotlinx.serialization.Serializable
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.dao.IntEntity

import org.jetbrains.exposed.v1.dao.IntEntityClass

object Courses : IntIdTable("courses") {
    val name = varchar("name", 128).uniqueIndex()
}

class Course(id: EntityID<Int>) : IntEntity(id) {
    var name by Courses.name

    companion object : IntEntityClass<Course>(Courses)

    fun toResponseDTO(): CourseResponseDTO {
        return CourseResponseDTO(name = name, id = id.value)
    }


}
@Serializable
data class  CourseResponseDTO(val id : Int, val name : String)
@Serializable
data class CourseCreateDTO(val name : String)
@Serializable
data class CourseUpdateDTO(val id : Int, val name : String? = null)

