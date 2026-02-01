package de.thm.mni.tuthor.fieldsofstudy

import de.thm.mni.tuthor.fieldOfStudy.FieldOfStudyService
import de.thm.mni.tuthor.fieldOfStudy.IFieldOfStudyRepo
import de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudyCreateDTO
import de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudyDomain
import de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudyUpdateDTO
import de.thm.mni.tuthor.helpers.IdNotFoundException
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class FieldOfStudyServiceTest {

    private val repo: IFieldOfStudyRepo = mock()
    private val service = FieldOfStudyService(repo)

    @Test
    fun getById_returns_field_when_found() {
        // given
        val domain = FieldOfStudyDomain(1, "Computer Science")
        whenever(repo.getById(1)).thenReturn(domain)

        // when
        val result = service.getById(1)

        // then
        assertEquals(1, result.id)
        assertEquals("Computer Science", result.name)
    }

    @Test
    fun getById_throws_exception_when_not_found() {
        // given
        whenever(repo.getById(42)).thenReturn(null)

        // when / then
        assertFailsWith<IdNotFoundException> {
            service.getById(42)
        }
    }

    @Test
    fun getAll_returns_all_fields() {
        // given
        whenever(repo.getAll()).thenReturn(
            listOf(
                FieldOfStudyDomain(1, "Computer Science"),
                FieldOfStudyDomain(2, "Mathematics")
            )
        )

        // when
        val result = service.getAll()

        // then
        assertEquals(2, result.size)
        assertEquals("Computer Science", result[0].name)
        assertEquals("Mathematics", result[1].name)
    }

    @Test
    fun create_returns_created_field() {
        // given
        val dto = FieldOfStudyCreateDTO("Physics")
        whenever(repo.create(dto)).thenReturn(FieldOfStudyDomain(3, "Physics"))

        // when
        val result = service.create(dto)

        // then
        assertEquals(3, result.id)
        assertEquals("Physics", result.name)
    }

    @Test
    fun findByName_returns_matching_fields() {
        // given
        whenever(repo.findByName("Math")).thenReturn(
            listOf(FieldOfStudyDomain(2, "Mathematics"))
        )

        // when
        val result = service.findByName("Math")

        // then
        assertEquals(1, result.size)
        assertEquals("Mathematics", result.first().name)
    }

    @Test
    fun update_returns_updated_field() {
        // given
        val dto = FieldOfStudyUpdateDTO(1, "CompSci")
        whenever(repo.update(dto)).thenReturn(FieldOfStudyDomain(1, "CompSci"))

        // when
        val result = service.update(dto)

        // then
        assertEquals(1, result.id)
        assertEquals("CompSci", result.name)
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
