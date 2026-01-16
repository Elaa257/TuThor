package de.thm.mni.tuthor.testData

import de.thm.mni.tuthor.api.SkillApi
import de.thm.mni.tuthor.types.Skill

class FakeSkillApi : SkillApi {
    private val allSkills = listOf(
        Skill(id = 1, name = "Java"),
        Skill(id = 2, name = "Latex")
    )

    override suspend fun getSkills(): List<Skill> {
        return allSkills
    }
}