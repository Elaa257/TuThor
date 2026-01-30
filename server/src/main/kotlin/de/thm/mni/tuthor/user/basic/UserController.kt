package de.thm.mni.tuthor.user.basic

import de.thm.mni.tuthor.auth.requireSameIdOrAdmin
import de.thm.mni.tuthor.helpers.getById
import de.thm.mni.tuthor.user.basic.models.UserCreateDTO
import de.thm.mni.tuthor.user.basic.models.UserUpdateDTO
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.plugins.*
import io.ktor.server.request.*
import io.ktor.server.response.respond
import io.ktor.server.routing.*

class UserController(val route: Route) {

    private val service = UserService()
    private val path = "/users"
    private val entityName = "User"

    fun routes() {
        create()
        getAll()
        byId()
        update()
        delete()
    }



    fun create() {
        route.route(path) {
            /**
             * Create a new user
             * @body application/json [UserCreateDTO] The user data
             * @response 201 [de.thm.mni.tuthor.user.basic.models.UserResponseDTO] User created
             * @response 400 The request was invalid
             * @tag User
             */
            post {
                val requestDTO = call.receive<UserCreateDTO>()
                val createdDTO = service.create(requestDTO)

                call.respond(HttpStatusCode.Created, createdDTO)
            }
        }
    }


    fun getAll() {
        route.route(path) {
            /**
             * Get all users
             * @response 200 [de.thm.mni.tuthor.user.basic.models.UserResponseDTO] A list of users
             * @tag User
             */
            get {
                val users = service.getAllUsers()

                call.respond(HttpStatusCode.OK, users)
            }
        }
    }


    fun byId() {
        route.route(path) {
            /**
             * Get a single user
             * @path id The ID of the user
             * @response 404 The user was not found
             * @response 200 [de.thm.mni.tuthor.user.basic.models.UserResponseDTO] The user
             * @tag User
             */
            get("/{id}") {
                call.getById(
                    entityName = entityName,
                    find = service::getById
                )
            }
        }
    }


    fun update() {
        route.route(path) {

            authenticate {
                /**
                 * Update an existing user
                 * @body application/json [UserUpdateDTO] The update data
                 * @response 200 [de.thm.mni.tuthor.user.basic.models.UserResponseDTO] User updated
                 * @response 400 The update request was empty or invalid
                 * @tag User
                 */
                patch {
                    val request = call.receive<UserUpdateDTO>()
                    requireSameIdOrAdmin(listOf(request.id))
                    val updatedDTO = service.update(request)

                    call.respond(HttpStatusCode.OK, updatedDTO)
                }
            }
        }
    }


    fun delete() {
        route.route(path) {

            authenticate {
                /**
                 * Delete a single user
                 * @path id The ID of the user
                 * @response 404 The user was not found
                 * @response 200 The user was deleted
                 * @tag User
                 */
                delete("/{id}") {
                    val id = call.parameters["id"]?.toIntOrNull()
                        ?: throw BadRequestException("Bad Request: Id missing")

                    requireSameIdOrAdmin(listOf(id))
                    if (service.delete(id)) {
                        call.respond(HttpStatusCode.OK, "User $id deleted successfully")
                    }
                    call.respond(HttpStatusCode.OK)


                }
            }
        }
    }
}
