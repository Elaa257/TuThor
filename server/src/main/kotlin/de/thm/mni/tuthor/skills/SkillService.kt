package de.thm.mni.tuthor.skills

import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.skills.models.SkillCreateDTO
import de.thm.mni.tuthor.skills.models.SkillDomain
import de.thm.mni.tuthor.skills.models.SkillResponseDTO
import de.thm.mni.tuthor.skills.models.SkillUpdateDTO
import org.jetbrains.exposed.v1.jdbc.transactions.transaction


class SkillService(
    private val skillRepo : ISkillRepo = SkillRepo()
){

    fun getById(id: Int): SkillResponseDTO {
        return skillRepo.getById(id)?.toResponseDTO() ?: throw IdNotFoundException(id, "Skill")
    }
    fun create(dto: SkillCreateDTO): SkillResponseDTO  {
        return skillRepo.create(dto).toResponseDTO()
    }

    fun getAll(): List<SkillResponseDTO> {
      return  skillRepo.getAll().map{it.toResponseDTO()}
    }
    fun update(dto: SkillUpdateDTO): SkillResponseDTO  {
      return  skillRepo.update(dto).toResponseDTO()
    }
    fun delete(id : Int) : Boolean {
      return  skillRepo.delete(id)
    }

}
fun SkillDomain.toResponseDTO() : SkillResponseDTO = SkillResponseDTO(
    id = this.id,
    name = this.name
)
