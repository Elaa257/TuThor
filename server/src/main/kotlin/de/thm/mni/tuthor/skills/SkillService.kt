package de.thm.mni.tuthor.skills

import de.thm.mni.tuthor.helpers.IdNotFoundException
import org.jetbrains.exposed.v1.jdbc.transactions.transaction


class SkillService(
    private val skillRepo : SkillRepo = SkillRepo()
){

    fun getById(id: Int): SkillResponseDTO {
        return transaction {
            skillRepo.getById(id)?.toResponseDTO() ?: throw IdNotFoundException(id, "Skill")
        }
    }
    fun create(dto: SkillCreateDTO): SkillResponseDTO = transaction {
        skillRepo.create(dto).toResponseDTO()
    }

    fun findByName(name: String): List<SkillResponseDTO> = transaction {
         skillRepo.findByName(name).map{it.toResponseDTO()}
    }
    fun getAll(): List<SkillResponseDTO> = transaction{
        skillRepo.getAll().map{it.toResponseDTO()}
    }
    fun update(dto: SkillUpdateDTO): SkillResponseDTO = transaction {

        skillRepo.update(dto).toResponseDTO()
    }
    fun delete(id : Int) : Boolean = transaction {
        skillRepo.delete(id)
    }

}
