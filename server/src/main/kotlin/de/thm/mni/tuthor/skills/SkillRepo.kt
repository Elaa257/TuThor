package de.thm.mni.tuthor.skills
import de.thm.mni.tuthor.templates.IdNotFoundException
import de.thm.mni.tuthor.templates.Repository
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.like
import org.jetbrains.exposed.v1.core.lowerCase
import org.jetbrains.exposed.v1.jdbc.transactions.transaction


class SkillRepo : Repository<Skill>{
    override val entityClass = Skill
    override val entityName: String = "Skill"

    fun create(dto : SkillCreateDTO): Skill {
             return transaction { Skill.new {
                 name = dto.name
                 description = dto.description} }

    }

    fun findByName(name : String) : List<Skill>{
       return transaction { Skill.find { Skills.name.lowerCase() like "%$name%".lowercase() }
           .orderBy(Skills.id to SortOrder.ASC)
           .toList() }
    }

     fun update(dto: SkillUpdateDTO): Skill {


        return transaction{ Skill.findByIdAndUpdate(dto.id) {
            it.name = dto.name ?: it.name }?:throw IdNotFoundException(dto.id, entityName)
        }
    }
}