package de.thm.mni.tuthor.users


import de.thm.mni.tuthor.course.models.CourseDomain
import de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudyDomain
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.skills.models.SkillDomain
import de.thm.mni.tuthor.university.models.UniversityDomain
import de.thm.mni.tuthor.user.basic.IUserRepo
import de.thm.mni.tuthor.user.basic.UserService
import de.thm.mni.tuthor.user.basic.models.UserCreateDTO
import de.thm.mni.tuthor.user.basic.models.UserDomain
import de.thm.mni.tuthor.user.basic.models.UserUpdateDTO
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class UserServiceTest {

    private val userRepo: IUserRepo = mock()
    private val service = UserService(userRepo)

    private fun sampleUserDomain() = UserDomain(
        id = 1,
        name = "Alice",
        email = "alice@example.com",
        university = UniversityDomain(1, "THM"),
        fieldOfStudy = FieldOfStudyDomain(1, "CS"),
        hourlyRate = 20,
        profilePicturePath = "uploads/1/profile.jpg",
        role = "user",
        skills = listOf(SkillDomain(1, "Kotlin")),
        courses = listOf(CourseDomain(1, "OOP"))
    )

    @Test
    fun getById_returns_user_when_found() {
        whenever(userRepo.getById(1)).thenReturn(sampleUserDomain())

        val result = service.getById(1)

        assertEquals("Alice", result.name)
        assertEquals("alice@example.com", result.email)
        assertEquals("THM", result.university.name)
        assertEquals("CS", result.fieldOfStudy.name)
    }

    @Test
    fun getById_throws_when_user_not_found() {
        whenever(userRepo.getById(42)).thenReturn(null)

        assertFailsWith<IdNotFoundException> {
            service.getById(42)
        }
    }

    @Test
    fun create_returns_created_user() {
        val dto = UserCreateDTO("Bob", 1, "bob@example.com", "pass", 1)
        whenever(userRepo.create(dto)).thenReturn(
            sampleUserDomain().copy(id = 2, name = "Bob", email = "bob@example.com")
        )

        val result = service.create(dto)

        assertEquals(2, result.id)
        assertEquals("Bob", result.name)
        assertEquals("bob@example.com", result.email)
    }

    @Test
    fun getAllUsers_returns_all_users() {
        whenever(userRepo.getAll()).thenReturn(
            listOf(sampleUserDomain(), sampleUserDomain().copy(id = 2, name = "Bob"))
        )

        val result = service.getAllUsers()

        assertEquals(2, result.size)
        assertEquals("Alice", result[0].name)
        assertEquals("Bob", result[1].name)
    }


    @Test
    fun update_returns_updated_user_without_profile_picture_change() {
        val dto = UserUpdateDTO(id = 1, profilePicture = true)
        whenever(userRepo.update(dto)).thenReturn(sampleUserDomain().copy(name = "Alice Updated"))

        val result = service.update(dto)

        assertEquals("Alice Updated", result.name)
        verify(userRepo).update(dto)
    }

    @Test
    fun delete_returns_true_when_successful() {
        whenever(userRepo.delete(1)).thenReturn(true)

        val result = service.delete(1)

        assertTrue(result)
        verify(userRepo).delete(1)
    }
}
