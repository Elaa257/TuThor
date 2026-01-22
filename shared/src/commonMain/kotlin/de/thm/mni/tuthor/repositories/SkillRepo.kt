package de.thm.mni.tuthor.repositories

import de.thm.mni.tuthor.api.SkillApi
import de.thm.mni.tuthor.types.Skill

class SkillRepo (private val api: SkillApi) {
    suspend fun getAllSkills(): List<Skill> {
        return api.getSkills()
    }

    suspend fun getSkillsById(ids: List<Int>): List<Skill> {
        return api.getSkillsById(ids)
    }
}