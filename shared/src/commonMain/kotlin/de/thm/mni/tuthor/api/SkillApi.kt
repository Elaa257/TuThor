package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.types.Skill

/**
 * Base interface for skill api
 */
interface SkillApi {
    suspend fun getSkills(): List<Skill>

}