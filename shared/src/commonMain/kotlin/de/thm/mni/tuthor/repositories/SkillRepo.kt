package de.thm.mni.tuthor.repositories

import de.thm.mni.tuthor.api.SkillApi
import de.thm.mni.tuthor.types.Skill

class SkillRepo (private val api: SkillApi) {
    /*TODO: use pager?*/
    suspend fun getAllSkills(): List<Skill> {
        return api.getSkills()
    }

    suspend fun getSkillById(id: Int): Skill {
        return api.getSkillById(id)
    }

    suspend fun getSkillsById(ids: List<Int>): List<Skill> {
        return api.getSkillsById(ids)
    }
}