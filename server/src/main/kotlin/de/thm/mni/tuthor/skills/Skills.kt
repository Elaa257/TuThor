package de.thm.mni.tuthor.skills



import kotlinx.serialization.Serializable
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.dao.IntEntity

import org.jetbrains.exposed.v1.dao.IntEntityClass

object Skills : IntIdTable("skills") { 
    val name = varchar("name", 128).uniqueIndex()
    val description = varchar("description", 128).uniqueIndex()
}

class Skill(id: EntityID<Int>) : IntEntity(id) {
    var name by Skills.name
    var description by Skills.description

    companion object : IntEntityClass<Skill>(Skills)

    fun toResponseDTO(): SkillResponseDTO {
        return SkillResponseDTO(name = name, id = id.value, description = description)
    }


}
@Serializable
data class SkillResponseDTO(val id : Int, val name : String, val description: String)
@Serializable
data class SkillCreateDTO(val name : String, val description: String)
@Serializable
data class SkillUpdateDTO(val id : Int, val name : String? = null, val description: String? = null)

