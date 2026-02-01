package de.thm.mni.tuthor.users


import de.thm.mni.tuthor.course.models.CourseDomain
import de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudyDomain
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.sessions.SessionRepo
import de.thm.mni.tuthor.skills.models.SkillDomain
import de.thm.mni.tuthor.university.models.UniversityDomain
import de.thm.mni.tuthor.user.basic.IUserRepo
import de.thm.mni.tuthor.user.basic.models.UserDomain
import de.thm.mni.tuthor.user.userProfile.UserProfileService
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class UserProfileServiceTest {

    private val userRepo: IUserRepo = mock()
    private val sessionRepo: SessionRepo = mock()
    private val service = UserProfileService(userRepo, sessionRepo)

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

    private fun sampleSkillDomains(): List<SkillDomain> = listOf(
        SkillDomain(1, "Kotlin"),
        SkillDomain(2, "Databases")
    )

    @Test
    fun getUserProfile_returns_profile_for_existing_user() {
        whenever(userRepo.getById(1)).thenReturn(sampleUserDomain())

        val result = service.getUserProfile(1)

        assertEquals("Alice", result.user.name)
        assertEquals(1, result.skills.size)
        assertEquals(1, result.courses.size)
        assertEquals("uploads/1/profile.jpg", result.profilePic)
    }

    @Test
    fun getUserProfile_throws_when_user_not_found() {
        whenever(userRepo.getById(42)).thenReturn(null)

        assertFailsWith<IdNotFoundException> {
            service.getUserProfile(42)
        }
    }

    @Test
    fun getAllSkills_returns_user_skills() {
        whenever(userRepo.getById(1)).thenReturn(sampleUserDomain())

        val result = service.getAllSkills(1)

        assertEquals(1, result.size)
        assertEquals("Kotlin", result.first().name)
    }

    @Test
    fun getAllCourses_returns_user_courses() {
        whenever(userRepo.getById(1)).thenReturn(sampleUserDomain())

        val result = service.getAllCourses(1)

        assertEquals(1, result.size)
        assertEquals("OOP", result.first().name)
    }


    @Test
    fun syncUserSkills_calls_repo_and_returns_profile() {
        whenever(userRepo.getById(1)).thenReturn(sampleUserDomain())
        whenever(
            userRepo.syncUserSkills(
                1,
                listOf(1, 2)
            )
        ).thenReturn(sampleUserDomain().copy(skills = sampleSkillDomains()))

        val result = service.syncUserSkills(1, listOf(1, 2))

        assertEquals(2, result.skills.size)
        verify(userRepo).syncUserSkills(1, listOf(1, 2))
    }

    @Test
    fun syncUserCourses_calls_repo_and_returns_profile() {
        val sampleCourseDomains = listOf(CourseDomain(1, "OOP"), CourseDomain(2, "CS"))

        whenever(userRepo.getById(1)).thenReturn(sampleUserDomain())
        whenever(
            userRepo.syncUserCourses(
                1,
                listOf(1, 2)
            )
        ).thenReturn(sampleUserDomain().copy(courses = sampleCourseDomains))
        val result = service.syncUserCourses(1, listOf(1, 2))

        assertEquals(2, result.courses.size)
        verify(userRepo).syncUserCourses(1, listOf(1, 2))
    }
}
