package de.thm.mni.tuthor.user

import de.thm.mni.tuthor.templates.*
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.*

class UserController(val route: Route) {

    private val service = UserService()
    private val path = "/users"
    private val entityName = "User"

    fun routes() {
        createUser()
        getUsers()
        byId()
        updateUser()
        deleteUser()
    }


    fun createUser() {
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


    fun getUsers() {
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


    fun updateUser() {
        route.route(path) {
            /**
             * Update an existing user
             * @body application/json [UserUpdateDTO] The update data
             * @response 200 [UserResponseDTO] User updated
             * @response 400 The update request was empty or invalid
             * @tag User
             */
            patch {
                val request = call.receive<UserUpdateDTO>()
                val updatedDTO = service.update(request)
                    ?: return@patch call.respond(
                        HttpStatusCode.BadRequest,
                        "Update request was empty"
                    )

                call.respond(HttpStatusCode.OK, updatedDTO)
            }
        }
    }


    fun deleteUser() {
        route.route(path) {
            /**
             * Delete a single user
             * @path id The ID of the user
             * @response 404 The user was not found
             * @response 200 The user was deleted
             * @tag User
             */
            delete("/{id}") {
                call.deleteById(
                    entityName = entityName,
                    delete = service::delete
                )
            }
        }
    }
}
