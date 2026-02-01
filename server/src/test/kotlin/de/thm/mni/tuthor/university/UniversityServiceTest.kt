package de.thm.mni.tuthor.university

import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.university.models.UniversityCreateDTO
import de.thm.mni.tuthor.university.models.UniversityDomain
import de.thm.mni.tuthor.university.models.UniversityUpdateDTO
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class UniversityServiceTest {

    private val repo: IUniversityRepo = mock()
    private val service = UniversityService(repo)

    @Test
    fun getById_returns_university_when_found() {

        val domain = UniversityDomain(1, "THM")
        whenever(repo.getById(1)).thenReturn(domain)


        val result = service.getById(1)

        // then
        assertEquals(1, result.id)
        assertEquals("THM", result.name)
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
    fun getAll_returns_all_universities() {
        // given
        whenever(repo.getAll()).thenReturn(
            listOf(
                UniversityDomain(1, "THM"),
                UniversityDomain(2, "Uni Gießen")
            )
        )

        // when
        val result = service.getAll()

        // then
        assertEquals(2, result.size)
        assertEquals("THM", result[0].name)
        assertEquals("Uni Gießen", result[1].name)
    }

    @Test
    fun create_returns_created_university() {
        // given
        val createDto = UniversityCreateDTO("THM")
        val domain = UniversityDomain(1, "THM")
        whenever(repo.create(createDto)).thenReturn(domain)

        // when
        val result = service.create(createDto)

        // then
        assertEquals(1, result.id)
        assertEquals("THM", result.name)
    }

    @Test
    fun findByName_returns_matching_universities() {
        // given
        whenever(repo.findByName("THM"))
            .thenReturn(listOf(UniversityDomain(1, "THM")))

        // when
        val result = service.findByName("THM")

        // then
        assertEquals(1, result.size)
        assertEquals("THM", result.first().name)
    }

    @Test
    fun update_returns_updated_university() {
        // given
        val updateDto = UniversityUpdateDTO(1, "New Name")
        val domain = UniversityDomain(1, "New Name")
        whenever(repo.update(updateDto)).thenReturn(domain)

        // when
        val result = service.update(updateDto)

        // then
        assertEquals(1, result.id)
        assertEquals("New Name", result.name)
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
