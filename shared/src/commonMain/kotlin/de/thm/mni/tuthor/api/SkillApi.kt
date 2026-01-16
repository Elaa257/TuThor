package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.types.Skill

/*TODO: replace?*/
interface SkillApi {
    suspend fun getSkills(): List<Skill>
}