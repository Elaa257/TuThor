package de.thm.mni.tuthor.integrationTestBase

import de.thm.mni.tuthor.course.CourseService
import de.thm.mni.tuthor.course.models.CourseCreateDTO
import de.thm.mni.tuthor.course.models.CourseUpdateDTO
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.skills.SkillService
import de.thm.mni.tuthor.skills.models.SkillCreateDTO
import de.thm.mni.tuthor.skills.models.SkillUpdateDTO
import de.thm.mni.tuthor.university.UniversityService
import de.thm.mni.tuthor.university.models.UniversityCreateDTO
import de.thm.mni.tuthor.university.models.UniversityUpdateDTO
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.assertThrows
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class SimpleServiceTest : ServiceTestIntegration() {
    val skillService = SkillService()
    val universityService = UniversityService()
    val courseService = CourseService()

    @BeforeTest
    override fun setup() {
        super.setup()
    }

    @Test
    fun crudTest() {
        transaction {
            val skillResponseDTO = skillService.create(SkillCreateDTO(name = "TestSkill"))
            val universityResponseDTO = universityService.create(UniversityCreateDTO(name = "TestUniversity"))
            val courseResponseDTO = courseService.create(CourseCreateDTO(name = "TestCourse"))

            //assertNotNull(skillService.findByName("TestSkill"))
            // assertEquals(1, skillService.findByName("TestSkill").count())
            assertEquals(skillResponseDTO, skillService.getById(skillResponseDTO.id))
            assertEquals(
                "somethingElse", skillService.update(
                    SkillUpdateDTO(
                        name = "somethingElse",
                        id = skillResponseDTO.id
                    )
                ).name
            )
            skillService.delete(skillResponseDTO.id)
            assertFalse(skillService.delete(skillResponseDTO.id))
            assertThrows<IdNotFoundException> { skillService.getById(skillResponseDTO.id) }


            assertNotNull(universityService.findByName("TestUniversity"))
            assertEquals(1, universityService.findByName("TestUniversity").count())
            assertEquals(universityResponseDTO, universityService.getById(universityResponseDTO.id))
            assertEquals(
                "somethingElse", universityService.update(
                    UniversityUpdateDTO(
                        name = "somethingElse",
                        id = universityResponseDTO.id
                    )
                ).name
            )
            universityService.delete(universityResponseDTO.id)

            assertFalse(universityService.delete(universityResponseDTO.id))
            assertThrows<IdNotFoundException> { universityService.getById(universityResponseDTO.id) }

            assertNotNull(courseService.findByName("TestCourse").count())
            assertEquals(1, courseService.findByName("TestCourse").count())
            assertEquals(courseResponseDTO, courseService.getById(courseResponseDTO.id))
            assertEquals(
                "somethingElse", courseService.update(
                    CourseUpdateDTO(
                        name = "somethingElse",
                        id = skillResponseDTO.id
                    )
                ).name
            )
            courseService.delete(courseResponseDTO.id)
            assertFalse(courseService.delete(courseResponseDTO.id))
            assertThrows<IdNotFoundException> { courseService.getById(courseResponseDTO.id) }

            rollback()
        }
    }
}