package de.thm.mni.tuthor.courses

import de.thm.mni.tuthor.course.CourseService
import de.thm.mni.tuthor.course.ICourseRepo
import de.thm.mni.tuthor.course.models.CourseCreateDTO
import de.thm.mni.tuthor.course.models.CourseDomain
import de.thm.mni.tuthor.helpers.IdNotFoundException
import org.mockito.Mockito.mock
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CourseServiceTest {

    private val repo: ICourseRepo = mock()
    private val service = CourseService(repo)

    @Test
    fun getById_returns_course_when_found() {
        whenever(repo.getById(1))
            .thenReturn(CourseDomain(1, "Databases"))

        val result = service.getById(1)

        assertEquals("Databases", result.name)
    }

    @Test
    fun getById_throws_exception_when_not_found() {
        whenever(repo.getById(1)).thenReturn(null)

        assertFailsWith<IdNotFoundException> {
            service.getById(1)
        }
    }

    @Test
    fun create_returns_created_course() {
        whenever(repo.create(any()))
            .thenReturn(CourseDomain(1, "Algorithms"))

        val result = service.create(CourseCreateDTO("Algorithms"))

        assertEquals("Algorithms", result.name)
    }
}
