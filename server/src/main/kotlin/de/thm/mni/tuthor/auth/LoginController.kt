package de.thm.mni.tuthor.auth

import de.thm.mni.tuthor.user.basic.UserRepo
import de.thm.mni.tuthor.user.basic.models.UserCreateDTO
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.security.interfaces.RSAPrivateKey

class LoginController (val route : Route, val privateKey: RSAPrivateKey){
    val loginService = LoginService(UserRepo())
    fun login() {
        /**
         * Log in as a user with email and password
         * @body application/json [LoginDTO] Email and Password
         * @response 201 [LoginResponseDTO] Login successful
         * @response 400 The request was invalid
         */
            route.route("/login"){
                post{
                    val request = call.receive<LoginDTO>()
                    val token = loginService.login(request, privateKey)
                        ?: call.respond(HttpStatusCode.Unauthorized, "Invalid email or password")

                call.respond(HttpStatusCode.OK, token)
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
                val response = loginService.register(requestDTO, privateKey)
                call.respond(response)

            }
        }
    }
}
