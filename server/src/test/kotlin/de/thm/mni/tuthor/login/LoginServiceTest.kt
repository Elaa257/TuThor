package de.thm.mni.tuthor.login

import de.thm.mni.tuthor.auth.LoginDTO
import de.thm.mni.tuthor.auth.LoginService
import de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudyDomain
import de.thm.mni.tuthor.helpers.HashingUtils
import de.thm.mni.tuthor.university.models.UniversityDomain
import de.thm.mni.tuthor.user.basic.UserRepo
import de.thm.mni.tuthor.user.basic.models.UserDomain
import de.thm.mni.tuthor.user.basic.models.UserCreateDTO
import de.thm.mni.tuthor.user.basic.models.UserLoginDomain
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.security.KeyPairGenerator
import java.security.interfaces.RSAPrivateKey
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class LoginServiceTest {

    private lateinit var service: LoginService
    private lateinit var userRepo: UserRepo
    private lateinit var privateKey: RSAPrivateKey

    @Before
    fun setup() {
        // Mock UserRepo
        userRepo = mock()
        service = LoginService(userRepo)

        // Generate temporary RSA key pair
        val keyPair = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.genKeyPair()
        privateKey = keyPair.private as RSAPrivateKey
    }

    private fun sampleUserDomain(): UserDomain {
        return UserDomain(
            id = 1,
            name = "Alice",
            email = "alice@example.com",
            university = UniversityDomain(1, "Uni"),
            fieldOfStudy = FieldOfStudyDomain(1, "studies"),
            hourlyRate = null,
            profilePicturePath = null,
            role = "user",
            skills = emptyList(),
            courses = emptyList()
        )
    }
    private fun sampleUserLoginDomain() : UserLoginDomain {
        return UserLoginDomain(
            id = 1,
            passwordHash = HashingUtils.hashPW("password"),
            role = "user"
        )
    }

    // -------------------
    // Login tests
    // -------------------

    @Test
    fun login_returns_token_for_valid_credentials() {
        val loginDTO = LoginDTO("alice@example.com", "password")

        // Mock repo to return a user
        whenever(userRepo.getByEmailLogin("alice@example.com"))
            .thenReturn(sampleUserLoginDomain())

        // Override HashingUtils.comparePW with always-true for this test
        val result = service.login(loginDTO, privateKey)

        assertNotNull(result)
        assert(result.token.isNotEmpty())
    }

    @Test
    fun login_returns_null_for_invalid_credentials() {
        val loginDTO = LoginDTO("alice@example.com", "wrong")

        whenever(userRepo.getByEmailLogin("alice@example.com"))
            .thenReturn(null) // user not found = invalid

        val result = service.login(loginDTO, privateKey)
        assertNull(result)
    }

    // -------------------
    // Register tests
    // -------------------

    @Test
    fun register_creates_user_and_returns_token() {
        val createDTO = UserCreateDTO(
            name = "Alice",
            university = 1,
            email = "alice@example.com",
            password = "password",
            fieldOfStudy = 1
        )

        whenever(userRepo.create(createDTO)).thenReturn(sampleUserDomain())

        val result = service.register(createDTO, privateKey)
        assertNotNull(result)
        assertEquals("Alice", result.user.name)
        assert(result.token.isNotEmpty())
    }
}
