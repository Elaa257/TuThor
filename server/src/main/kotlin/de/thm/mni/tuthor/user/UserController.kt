package de.thm.mni.tuthor.user

import de.thm.mni.tuthor.auth.requireSameIdOrAdmin
import de.thm.mni.tuthor.helpers.*
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.principal
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.request.receive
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
             * @response 201 [UserResponseDTO] User created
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
             * @query name Filter users by name
             * @response 200 [UserResponseDTO] A list of users
             * @tag User
             */
            get {
                val name = call.request.queryParameters["name"]
                val users = if (name == null) {
                    service.getAllUsers()
                } else {
                    service.findByName(name)
                }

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
             * @response 200 [UserResponseDTO] The user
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
            /**
             * Update an existing user
             * @body application/json [UserUpdateDTO] The update data
             * @response 200 [UserResponseDTO] User updated
             * @response 400 The update request was empty or invalid
             * @tag User
             */
            authenticate {
                patch {

                    val request = call.receive<UserUpdateDTO>()
                    requireSameIdOrAdmin(listOf(request.id))
                    val updatedDTO = service.update(request)
                        ?: return@patch call.respond(
                            HttpStatusCode.BadRequest,
                            "Update request was empty"
                        )

                    call.respond(HttpStatusCode.OK, updatedDTO)
                }
            }
        }
    }


    fun delete() {
        route.route(path) {
            /**
             * Delete a single user
             * @path id The ID of the user
             * @response 404 The user was not found
             * @response 200 The user was deleted
             * @tag User
             */
            authenticate {
                delete("/{id}") {
                    val id = call.parameters["id"]?.toInt()
                        ?: throw BadRequestException("Bad Request: Id missing")

                    requireSameIdOrAdmin(listOf(id))
                    if (service.delete(id)) {
                        call.respond(HttpStatusCode.OK, "User $id deleted successfully")
                    }


                }
            }
        }
    }
}
