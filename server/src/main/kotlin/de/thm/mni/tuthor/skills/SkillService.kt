package de.thm.mni.tuthor.skills

import kotlin.collections.map


class SkillService(
    private val skillRepo : SkillRepo = SkillRepo()
){

    fun getById(id: Int): SkillResponseDTO {
        return skillRepo.getById(id).toResponseDTO()
    }
    fun create(dto: SkillCreateDTO): SkillResponseDTO {
        return skillRepo.create(dto).toResponseDTO()
    }

    fun findByName(name: String): List<SkillResponseDTO> {
        return skillRepo.findByName(name).map{it.toResponseDTO()}
    }
    fun getAll(): List<SkillResponseDTO> {
        return skillRepo.getAll().map{it.toResponseDTO()}
    }
    fun update(dto: SkillUpdateDTO): SkillResponseDTO {

        return skillRepo.update(dto).toResponseDTO()
    }
    fun delete(id : Int) : Boolean{
        return skillRepo.delete(id)
    }

}
