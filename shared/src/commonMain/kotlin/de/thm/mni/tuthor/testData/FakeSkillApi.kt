package de.thm.mni.tuthor.testData

import de.thm.mni.tuthor.api.SkillApi
import de.thm.mni.tuthor.types.Skill

/*
class FakeSkillApi : SkillApi {
    private val allSkills = listOf(
        Skill(id = 1, name = "Java"),
        Skill(id = 2, name = "Latex")
    )

    override suspend fun getSkills(): List<Skill> {
        return allSkills
    }

    override suspend fun getSkillById(id: Int): Skill {
        return allSkills.find { it.id == id }
            ?: error("Skill with id=$id not found")
    }

    override suspend fun getSkillsById(ids: List<Int>): List<Skill> {
        val skills = allSkills.filter { it.id in ids }
        if (skills.size != ids.size) {
            val missingIds = ids - skills.map { it.id }
            error("Skills with ids $missingIds not found")
        }
        return skills
    }
}*/