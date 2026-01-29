package de.thm.mni.tuthor.course.models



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
}
data class CourseDomain(val id: Int, val name: String)

