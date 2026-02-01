package de.thm.mni.tuthor.skills

import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.skills.models.SkillCreateDTO
import de.thm.mni.tuthor.skills.models.SkillDomain
import de.thm.mni.tuthor.skills.models.SkillUpdateDTO
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class SkillServiceTest {

    private val repo: ISkillRepo = mock()
    private val service = SkillService(repo)

    @Test
    fun getById_returns_skill_when_found() {
        // given
        whenever(repo.getById(1))
            .thenReturn(SkillDomain(1, "Kotlin"))

        // when
        val result = service.getById(1)

        // then
        assertEquals(1, result.id)
        assertEquals("Kotlin", result.name)
    }

    @Test
    fun getById_throws_exception_when_not_found() {
        // given
        whenever(repo.getById(99)).thenReturn(null)

        // when / then
        assertFailsWith<IdNotFoundException> {
            service.getById(99)
        }
    }

    @Test
    fun create_returns_created_skill() {
        // given
        val dto = SkillCreateDTO("Kotlin")
        whenever(repo.create(dto))
            .thenReturn(SkillDomain(1, "Kotlin"))

        // when
        val result = service.create(dto)

        // then
        assertEquals(1, result.id)
        assertEquals("Kotlin", result.name)
    }

    @Test
    fun getAll_returns_all_skills() {
        // given
        whenever(repo.getAll()).thenReturn(
            listOf(
                SkillDomain(1, "Kotlin"),
                SkillDomain(2, "Java")
            )
        )

        // when
        val result = service.getAll()

        // then
        assertEquals(2, result.size)
        assertEquals("Kotlin", result[0].name)
        assertEquals("Java", result[1].name)
    }

    @Test
    fun update_returns_updated_skill() {
        // given
        val dto = SkillUpdateDTO(1, "Advanced Kotlin")
        whenever(repo.update(dto))
            .thenReturn(SkillDomain(1, "Advanced Kotlin"))

        // when
        val result = service.update(dto)

        // then
        assertEquals(1, result.id)
        assertEquals("Advanced Kotlin", result.name)
    }

    @Test
    fun delete_returns_true_when_successful() {
        // given
        whenever(repo.delete(1)).thenReturn(true)

        // when
        val result = service.delete(1)

        // then
        assertTrue(result)
    }
}
