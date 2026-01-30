package de.thm.mni.tuthor.junctionTables

import de.thm.mni.tuthor.course.models.Courses
import de.thm.mni.tuthor.user.basic.models.Users
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.Table

object UserCourses : Table("user_courses") {
    val user = reference("user_id", Users, ReferenceOption.CASCADE)
    val course = reference("course_id", Courses, ReferenceOption.CASCADE)
    override val primaryKey = PrimaryKey(user, course)
}