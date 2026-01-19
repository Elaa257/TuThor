package de.thm.mni.tuthor.sessions

import de.thm.mni.tuthor.auth.Role
import de.thm.mni.tuthor.auth.getAuthenticatedUser
import de.thm.mni.tuthor.auth.requireRole
import de.thm.mni.tuthor.auth.requireSameIdOrAdmin

import io.ktor.http.HttpStatusCode

import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.patch
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import kotlin.text.toIntOrNull

class SessionController(val route: Route) {

    private val service = SessionService()
    private val path = "/sessions"
    private val entityName = "Session"

    fun routes() {
        create()
        getAll()
        byId()
        update()
        delete()
    }


    fun create() {
        route.route(path) {
            authenticate {
                /**
                 * Create a new session
                 * @body application/json [SessionCreateDTO] The session data
                 * @response 201 [SessionResponseDTO] Session created
                 * @response 400 The request was invalid
                 * @tag Session
                 */
                post {
                    val requestDTO = call.receive<SessionCreateDTO>()
                    requireSameIdOrAdmin(listOf(requestDTO.providerId))
                    val createdDTO = service.create(requestDTO)

                    call.respond(HttpStatusCode.Created, createdDTO)
                }
            }
        }
    }

    fun getAll() {
        route.route(path) {
            authenticate {
                /**
                 * Get all sessions.
                 * @query name Filter sessions by name
                 * @response 200 [SessionResponseDTO] A list of sessions
                 * @tag Session
                 */
                get {
                    requireRole(Role.ADMIN)
                    val sessions = service.getAll()
                    call.respond(status = HttpStatusCode.OK, message = sessions)
                }
            }
        }
    }


    fun byId() {
        route.route(path) {
            authenticate {
                /**
                 * Get a single session
                 * @path id The ID of the session
                 * @response 404 The session was not found
                 * @response 200 [SessionResponseDTO] The session
                 * @tag Session
                 */
                get("/{id}") {
                    val id = call.parameters["id"]?.toIntOrNull()
                        ?: call.respond(HttpStatusCode.BadRequest)
                    val user = getAuthenticatedUser()
                    service.getById(id as Int,  user)

                }
            }
        }
    }


    fun update() {
        route.route(path) {
            authenticate {
                /**
                 * Update an existing session
                 * @body application/json [SessionUpdateDTO] The update data
                 * @response 200 [SessionResponseDTO] Session updated
                 * @response 400 The update request was empty or invalid
                 * @tag Session
                 */
                patch {
                    requireRole(Role.ADMIN)
                    val request = call.receive<SessionUpdateDTO>()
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
                 * Delete a single session
                 * @path id The ID of the session
                 * @response 404 The session was not found
                 * @response 200 The session was deleted
                 * @tag Session
                 */
                delete("/{id}") {
                    val id = call.parameters["id"]?.toIntOrNull()
                        ?: call.respond(HttpStatusCode.BadRequest)
                    val user = getAuthenticatedUser()
                    service.delete(id as Int,  user)
                }
            }
        }
    }
}