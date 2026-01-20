package de.thm.mni.tuthor.util

import de.thm.mni.tuthor.dto.UserDTO
import de.thm.mni.tuthor.dto.toUser
import de.thm.mni.tuthor.repositories.FieldOfStudyRepo
import de.thm.mni.tuthor.repositories.ModuleRepo
import de.thm.mni.tuthor.repositories.SkillRepo
import de.thm.mni.tuthor.repositories.UniversityRepository
import de.thm.mni.tuthor.types.User

class UserMapper(
    private val universityRepo: UniversityRepository,
    private val fieldRepo: FieldOfStudyRepo,
    private val moduleRepo: ModuleRepo,
    private val skillRepo: SkillRepo
) {
    suspend fun map(dto: UserDTO): User {
        val universities = universityRepo
            .getUniversitiesById(listOf(dto.universityId))
            .associateBy { it.id }

        val fields = fieldRepo
            .getFieldsOfStudyById(listOf(dto.fieldOfStudyId))
            .associateBy { it.id }

        val modules = moduleRepo
            .getModulesById(dto.moduleIds)
            .associateBy { it.id }

        val skills = skillRepo
            .getSkillsById(dto.skillIds)
            .associateBy { it.id }

        return dto.toUser(
            universities = universities,
            fields = fields,
            modules = modules,
            skills = skills
        )
    }

    suspend fun mapList(dtos: List<UserDTO>): List<User>  {
        if (dtos.isEmpty()) return emptyList()

        val universityIds = dtos.map { it.universityId }.distinct()
        val fieldIds = dtos.map { it.fieldOfStudyId }.distinct()
        val moduleIds = dtos.flatMap { it.moduleIds }.distinct()
        val skillIds = dtos.flatMap { it.skillIds }.distinct()

        val universities = universityRepo
            .getUniversitiesById(universityIds)
            .associateBy { it.id }

        val fields = fieldRepo
            .getFieldsOfStudyById(fieldIds)
            .associateBy { it.id }

        val modules = moduleRepo
            .getModulesById(moduleIds)
            .associateBy { it.id }

        val skills = skillRepo
            .getSkillsById(skillIds)
            .associateBy { it.id }

        return dtos.map { dto ->
            dto.toUser(
                universities = universities,
                fields = fields,
                modules = modules,
                skills = skills
            )
        }
    }
}
