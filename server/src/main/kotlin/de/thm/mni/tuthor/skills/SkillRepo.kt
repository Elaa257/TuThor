package de.thm.mni.tuthor.skills
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.skills.models.Skill
import de.thm.mni.tuthor.skills.models.SkillCreateDTO
import de.thm.mni.tuthor.skills.models.SkillDomain
import de.thm.mni.tuthor.skills.models.SkillUpdateDTO
import de.thm.mni.tuthor.skills.models.Skills
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.like
import org.jetbrains.exposed.v1.core.lowerCase
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

interface ISkillRepo{
    fun create(skill :SkillCreateDTO) : SkillDomain
    fun getById(id: Int): SkillDomain?
    fun delete(id : Int) : Boolean
    fun getAll() : List<SkillDomain>
    fun update(dto: SkillUpdateDTO): SkillDomain
}
class SkillRepo : ISkillRepo{

    override fun create(skill : SkillCreateDTO): SkillDomain {
             return  Skill.new {
                 name = skill.name
                }.toDomain()

    }
    override fun getById(id: Int) = transaction{
        Skill.findById(id)?.toDomain()
    }
    override fun getAll() = transaction{
        Skill.all().map { it.toDomain() }
    }

     override fun update(dto: SkillUpdateDTO): SkillDomain = transaction {
          Skill.findByIdAndUpdate(dto.id) {
            it.name = dto.name ?: it.name }?.toDomain() ?:throw IdNotFoundException(dto.id, "Skill")
    }

    override fun delete(id : Int) : Boolean{
        val toDelete = Skill.findById(id)
        toDelete?.let {
            it.delete()
            return true
        }
        return false
    }

    fun Skill.toDomain() : SkillDomain {
    return SkillDomain(
        id = id.value,
        name = name
    )
    }
}