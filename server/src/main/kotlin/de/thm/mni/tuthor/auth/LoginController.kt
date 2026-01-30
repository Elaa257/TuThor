package de.thm.mni.tuthor.auth

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import de.thm.mni.tuthor.helpers.HashingUtils
import de.thm.mni.tuthor.user.basic.models.User
import de.thm.mni.tuthor.user.basic.models.UserCreateDTO
import de.thm.mni.tuthor.user.basic.UserRepo
import de.thm.mni.tuthor.user.basic.UserService
import de.thm.mni.tuthor.user.basic.models.Users
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.security.interfaces.RSAPrivateKey
import java.util.*

class LoginController (val route : Route, val privateKey: RSAPrivateKey){
    val userService = UserService(UserRepo())
    fun login() {
        /**
         * Log in as a user with email and password
         * @body application/json [LoginDTO] Email and Password
         * @response 201 [LoginResponseDTO] Login successful
         * @response 400 The request was invalid
         */
            route.route("/login"){
                post{
                    val request = try {
                        call.receive<LoginDTO>()
                    } catch (e: Exception) {
                        println("Serialization Error: ${e.message}")
                        null
                    }
                    println(request is LoginDTO)

            // 1. Find user by email
            val userRecord = transaction {
                User.find{Users.email eq request!!.email}
                    .map {
                        object {
                            val id = it.id.value
                            val hashedPassword = it.passwordHash
                            val role = it.role
                        }
                    }
                    .singleOrNull()
            }

            // 2. Check password with BCrypt
            if (userRecord != null && HashingUtils.comparePW(request!!.password, userRecord.hashedPassword) ){

                // 3. Create the JWT
                val token = JWT.create()
                    .withIssuer("de.thm.mni.tuthor")
                    .withAudience("tuthor-users")
                    .withClaim("userId", userRecord.id.toString())
                    .withClaim("role", userRecord.role)
                    .withExpiresAt(Date(System.currentTimeMillis() + 3_600_000)) // 1 hour TODO maybe refresh tokens
                    .sign(Algorithm.RSA256(null, privateKey))
                call.respond(HttpStatusCode.OK, LoginResponseDTO(token))
            } else {
                call.respond(HttpStatusCode.Unauthorized, "Invalid email or password")
            }
        }
    }
    }
    fun register(){//TODO change in the great refactoring
        route.route(
            /**
             * Register a new user with email and password
             * @body application/json [UserCreateDTO]
             * @response 201 [UserRegisterDTO] User successfully registered and logged in
             * @response 400 The request was invalid
             */
            "/register"){
            post{
                val requestDTO = call.receive<UserCreateDTO>()
                val createdUser = userService.create(requestDTO)
                val token = JWT.create()
                    .withIssuer("de.thm.mni.tuthor")
                    .withAudience("tuthor-users")
                    .withClaim("userId", createdUser.id.toString())
                    .withClaim("role", Role.USER.value)
                    .withExpiresAt(Date(System.currentTimeMillis() + 3_600_000)) // 1 hour TODO maybe refresh tokens
                    .sign(Algorithm.RSA256(null, privateKey))

                val responseDTO = UserRegisterDTO(createdUser, token)
                call.respond(responseDTO)

            }
        }
    }
}
