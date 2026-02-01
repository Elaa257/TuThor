package de.thm.mni.tuthor.users

import de.thm.mni.tuthor.auth.AuthenticatedUser
import de.thm.mni.tuthor.auth.Role
import de.thm.mni.tuthor.helpers.HashingUtils
import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.integrationTestBase.ServiceTestIntegration
import de.thm.mni.tuthor.university.UniversityService
import de.thm.mni.tuthor.user.basic.models.UserCreateDTO
import de.thm.mni.tuthor.user.basic.UserService
import de.thm.mni.tuthor.user.userProfile.UserProfileFilterDTO
import de.thm.mni.tuthor.user.userProfile.UserProfileService
import de.thm.mni.tuthor.user.basic.UserRepo
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.test.*

class UserServiceTestIntegration : ServiceTestIntegration() {
    val userService = UserService()
    val universityService = UniversityService()
    val userProfileService = UserProfileService(UserRepo())

    @BeforeTest
    override fun setup() {
        super.setup()
    }

    @Test
    fun passwordIsHashed() = transaction {
        val dto = UserCreateDTO(
            name = "Secure User",
            university = 1,
            email = "secure@test.de",
            password = "plaintext",
            fieldOfStudy = 1
        )

        val user = userService.create(dto)
        val stored = de.thm.mni.tuthor.user.basic.models.User.findById(user.id)!!
        assertNotEquals("plaintext", stored.passwordHash)
        assert(HashingUtils.comparePW("plaintext", stored.passwordHash))
        rollback()
    }



    @Test
    fun userProfileLoadsProperties() = transaction {
        // Alice (id=1) has seeded skills and courses
        val profile = userProfileService.getUserProfile(1)
        assert(profile.skills.isNotEmpty()) { "User 1 should have skills" }
        assert(profile.courses.isNotEmpty()) { "User 1 should have courses" }
        rollback()
    }

    @Test
    fun getByFiltersExcludesSelf() = transaction {
        val filter = UserProfileFilterDTO()
        val createdUser = userService.create(
            UserCreateDTO(
                name = "Testy McTestFace",
                university = 1,
                email = "test@testmail.com",
                password = "password",
                fieldOfStudy = 2
            )
        )

        val filteredUsers = userProfileService.getByFilters(
            filters = filter,
            query = null,
            user = AuthenticatedUser(createdUser.id, Role.USER)
        )

        assert(filteredUsers.isNotEmpty())
        assert(filteredUsers.none { it.user.id == createdUser.id }) { "Filtered users should not include self" }
        rollback()
    }
    @Test
    fun combinedFiltersExcludeSelf() = transaction {
        val user = userService.create(
            UserCreateDTO(
                name = "FilterSelf",
                university = 1,
                email = "filterself@test.com",
                password = "pw",
                fieldOfStudy = 1
            )
        )
        val filter = UserProfileFilterDTO(
            universities = listOf(1),
            fieldsOfStudy = listOf(1),
            skills = listOf(1),
            courses = listOf(1)
        )
        val results = userProfileService.getByFilters(
            filters = filter,
            query = "FilterSelf",
            user = AuthenticatedUser(user.id, Role.USER)
        )
        assertTrue(results.none { it.user.id == user.id })
        rollback()
    }



    @Test
    fun updateUserProperties() = transaction {
        val user = userService.create(
            UserCreateDTO(
                name = "Updater",
                university = 1,
                email = "updater@test.com",
                password = "pw",
                fieldOfStudy = 1
            )
        )
        val updated = userService.update(
            de.thm.mni.tuthor.user.basic.models.UserUpdateDTO(
                id = user.id,
                name = "Updated Name",
                hourlyRate = 50,
            )
        )
        assertEquals("Updated Name", updated.name)
        assertEquals(50, updated.hourlyRate)
        rollback()
    }

    @Test
    fun deleteUserRemovesFromDb() = transaction {
        val user = userService.create(
            UserCreateDTO(
                name = "ToDelete",
                university = 1,
                email = "delete@test.com",
                password = "pw",
                fieldOfStudy = 1
            )
        )

        val deleted = userService.delete(user.id)
        assertTrue(deleted)

        val fetch = runCatching { userService.getById(user.id) }
        assertTrue(fetch.isFailure)
        rollback()
    }

    @Test
    fun filterByUniversityAndField() = transaction {
        val filter = UserProfileFilterDTO(
            universities = listOf(1),
            fieldsOfStudy = listOf(1)
        )
        val filtered = userProfileService.getByFilters(
            filters = filter,
            query = null,
            user = AuthenticatedUser(5, Role.USER) // Edward
        )
        assert(filtered.all { it.user.university.id == 1 && it.user.fieldOfStudy.id == 1 })
        rollback()
    }

    @Test
    fun searchByNameQuery() = transaction {
        val filter = UserProfileFilterDTO()
        val results = userProfileService.getByFilters(
            filters = filter,
            query = "Alice",
            user = AuthenticatedUser(2, Role.USER) // Bob
        )
        assert(results.size == 1)
        assertTrue(results.any { it.user.name.contains("Alice") })
        rollback()
    }
    @Test
    fun creatingUserWithExistingEmailFails() = transaction {
        val existingEmail = "alice.f@stud.thm.de" // seeded Alice
        val dto = UserCreateDTO(
            name = "Duplicate",
            university = 1,
            email = existingEmail,
            password = "pw",
            fieldOfStudy = 1
        )
        assertFailsWith<Exception> {
            userService.create(dto)
        }
        rollback()
    }

    @Test
    fun filterBySkillReturnsCorrectUsers() = transaction {
        val filter = UserProfileFilterDTO(skills = listOf(1)) // Kotlin skill
        val results = userProfileService.getByFilters(
            filters = filter,
            query = null,
            user = AuthenticatedUser(2, Role.USER) // Bob
        )
        assert(results.isNotEmpty())
        assert(results.all { it.skills.any { it.id == 1 } }) // every result has Kotlin skill
        rollback()
    }

    @Test
    fun filterByCourseReturnsCorrectUsers() = transaction {
        val filter = UserProfileFilterDTO(courses = listOf(1)) // "Programmieren 1"
        val results = userProfileService.getByFilters(
            filters = filter,
            query = null,
            user = AuthenticatedUser(2, Role.USER)
        )
        assert(results.isNotEmpty())
        assert(results.all { it.courses.any { it.id == 1 } }) // all users have course 1
        rollback()
    }

    @Test
    fun getUserByIdReturnsCorrectUser() = transaction {
        val user = userService.create(
            UserCreateDTO(
                name = "IdTest",
                university = 1,
                email = "idtest@test.com",
                password = "pw",
                fieldOfStudy = 1
            )
        )
        val fetched = userService.getById(user.id)
        assertEquals(user.id, fetched.id)
        assertEquals("IdTest", fetched.name)
        rollback()
    }
    @Test
    fun syncUserSkillsOverwritesExisting() = transaction {
        val userId = 1

        val profile = userProfileService.syncUserSkills(userId, listOf(2))

        assertEquals(1, profile.skills.size)
        assertEquals(2, profile.skills.first().id)
        rollback()
    }

    @Test
    fun invalidUserIdsFail(){
        assertFailsWith<IdNotFoundException>{userProfileService.getUserProfile(-1)}
        assertFailsWith<IdNotFoundException>{userProfileService.getUserProfile(1111111111)}
    }
}

