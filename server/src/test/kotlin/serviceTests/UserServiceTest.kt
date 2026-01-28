package serviceTests

import de.thm.mni.tuthor.repositories.UserRepository
import de.thm.mni.tuthor.university.UniversityService
import de.thm.mni.tuthor.user.User
import de.thm.mni.tuthor.user.UserCreateDTO
import de.thm.mni.tuthor.user.UserRepo
import de.thm.mni.tuthor.user.UserService
import de.thm.mni.tuthor.userProfile.UserProfileFilterDTO
import de.thm.mni.tuthor.userProfile.UserProfileService
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertNotEquals

class UserServiceTests : ServiceTest(){
    val userService = UserService()
    val universityService = UniversityService()
    val userProfileService = UserProfileService(UserRepo())
    @BeforeTest
    override fun setup(){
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

        val stored = User.findById(user.id)!!
        assertNotEquals("plaintext",stored.passwordHash )
        rollback()
    }

    @Test
    fun userProfileLoadsProperties() {
        transaction {
            assert(!userProfileService.getUserProfile(1).skills.isEmpty())
            assert(!userProfileService.getUserProfile(1).courses.isEmpty())
        }
    }
    fun userProfileFiltersWorkProperly(){
        transaction{
            val filter1 = UserProfileFilterDTO(
                universities = listOf(1),
                skills = listOf(1),
                fieldsOfStudy = listOf(2),
                hourlyRate = 10
            )
           val createdUser = userService.create(UserCreateDTO(
                name = "Testy McTestFace",
                university = 1,
                email = "test@testmail.com",
                password = "password",
                fieldOfStudy = 2
            ))


            rollback()
        }

    }



}
