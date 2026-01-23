package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.types.Skill

interface SkillApi {
    suspend fun getSkills(): List<Skill>

}