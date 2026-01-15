package de.thm.mni.tuthor.junctionTables

import de.thm.mni.tuthor.skills.Skill
import de.thm.mni.tuthor.skills.Skills
import de.thm.mni.tuthor.user.User
import de.thm.mni.tuthor.user.Users
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass

object UserCourses : IntIdTable("user_courses") {
    val user = integer("user_id").references(Users.id)
    val course = integer("course_id").references(Skills.id)
}

class UserCourse(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<UserSkill>(UserSkills)
    var user by User referencedOn UserCourses.user
    var skill by Skill referencedOn UserCourses.course

}