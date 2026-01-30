package de.thm.mni.tuthor.junctionTables

import de.thm.mni.tuthor.junctionTables.UserCourses.course
import de.thm.mni.tuthor.skills.models.Skills
import de.thm.mni.tuthor.user.basic.models.Users
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.Table

object UserSkills : Table("user_skills") {
    val user = reference("user", Users, onDelete = ReferenceOption.CASCADE)
    val skill = reference("skill", Skills, onDelete = ReferenceOption.CASCADE)
    override val primaryKey = PrimaryKey(user, course)
}


