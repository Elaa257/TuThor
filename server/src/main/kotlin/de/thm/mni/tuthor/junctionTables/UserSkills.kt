package de.thm.mni.tuthor.junctionTables

import de.thm.mni.tuthor.skills.Skill
import de.thm.mni.tuthor.skills.Skills
import de.thm.mni.tuthor.user.User
import de.thm.mni.tuthor.user.Users

import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass

object UserSkills : IntIdTable("user_skills") {
    val user = integer("user_id").references(Users.id)
    val skill = integer("skill_id").references(Skills.id)
}

class UserSkill(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<UserSkill>(UserSkills)
    var user by User referencedOn UserSkills.user
    var skill by Skill referencedOn UserSkills.skill

}