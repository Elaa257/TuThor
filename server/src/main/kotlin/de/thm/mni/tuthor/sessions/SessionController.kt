package de.thm.mni.tuthor.sessions

import de.thm.mni.tuthor.templates.deleteById
import de.thm.mni.tuthor.templates.getById
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.patch
import io.ktor.server.routing.post
import io.ktor.server.routing.route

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
            /**
             * Create a new session
             * @body application/json [SessionCreateDTO] The session data
             * @response 201 [SessionResponseDTO] Session created
             * @response 400 The request was invalid
             * @tag Session
             */
            post {
                val requestDTO = call.receive<SessionCreateDTO>()
                val createdDTO = service.create(requestDTO)

                call.respond(HttpStatusCode.Created, createdDTO)
            }
        }
    }


    fun getAll() {
        route.route(path) {
            /**
             * Get all sessions, optionally filtered by name
             * @query name Filter sessions by name
             * @response 200 [SessionResponseDTO] A list of sessions
             * @tag Session
             */
            get {
                    val sessions = service.getAll()


                call.respond(status =HttpStatusCode.OK, message = sessions)
            }
        }
    }


    fun byId() {
        route.route(path) {
            /**
             * Get a single session
             * @path id The ID of the session
             * @response 404 The session was not found
             * @response 200 [SessionResponseDTO] The session
             * @tag Session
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
             * Update an existing session
             * @body application/json [SessionUpdateDTO] The update data
             * @response 200 [SessionResponseDTO] Session updated
             * @response 400 The update request was empty or invalid
             * @tag Session
             */
            patch {
                val request = call.receive<SessionUpdateDTO>()
                val updatedDTO = service.update(request)

                call.respond(HttpStatusCode.OK, updatedDTO)
            }
        }
    }


    fun delete() {
        route.route(path) {
            /**
             * Delete a single session
             * @path id The ID of the session
             * @response 404 The session was not found
             * @response 200 The session was deleted
             * @tag Session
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