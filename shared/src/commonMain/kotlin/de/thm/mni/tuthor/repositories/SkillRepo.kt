package de.thm.mni.tuthor.repositories

import de.thm.mni.tuthor.api.SkillApi
import de.thm.mni.tuthor.types.Skill

/**
 * Repository implementation for skill-related API operations.
 *
 * @property api The underlying [SkillApi] service for HTTP communication
 */
class SkillRepo (private val api: SkillApi) {
    suspend fun getAllSkills(): List<Skill> {
        return api.getSkills()
    }
}