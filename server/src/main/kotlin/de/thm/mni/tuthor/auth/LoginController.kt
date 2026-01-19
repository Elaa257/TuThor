package de.thm.mni.tuthor.auth

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import de.thm.mni.tuthor.helpers.HashingUtils
import de.thm.mni.tuthor.user.User
import de.thm.mni.tuthor.user.Users
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.security.interfaces.RSAPrivateKey
import java.util.Date

class LoginController (val route : Route, val privateKey: RSAPrivateKey){
    fun login() {
        /**
         * Log in as a user with email and password
         * @body application/json [LoginDTO] The field of study data
         * @response 201 [LoginResponseDTO] FieldOfStudy created
         * @response 400 The request was invalid
         * @tag FieldOfStudy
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
                print(token)
                call.respond(HttpStatusCode.OK, LoginResponseDTO(token))
            } else {
                call.respond(HttpStatusCode.Unauthorized, "Invalid email or password")
            }
        }
    }
    }
}
