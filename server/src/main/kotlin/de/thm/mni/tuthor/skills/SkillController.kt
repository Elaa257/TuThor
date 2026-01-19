package de.thm.mni.tuthor.skills

import de.thm.mni.tuthor.auth.Role
import de.thm.mni.tuthor.auth.getAuthenticatedUser
import de.thm.mni.tuthor.auth.requireRole
import de.thm.mni.tuthor.helpers.deleteById
import de.thm.mni.tuthor.helpers.getById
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

class SkillController(val route: Route) {

    private val service = SkillService()
    private val path = "/skills"
    private val entityName = "Skill"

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
             * Create a new skill
             * @body application/json [SkillCreateDTO] The skill data
             * @response 201 [SkillResponseDTO] Skill created
             * @response 400 The request was invalid
             * @tag Skill
             */
            authenticate {
                post {
                    requireRole(Role.ADMIN)
                    val requestDTO = call.receive<SkillCreateDTO>()
                    val createdDTO = service.create(requestDTO)

                    call.respond(HttpStatusCode.Created, createdDTO)

                }
            }
        }
    }


    fun getAll() {
        route.route(path) {
            /**
             * Get all skills, optionally filtered by name
             * @query name Filter universities by name
             * @response 200 [SkillResponseDTO] A list of universities
             * @tag Skill
             */
            get {
                val name = call.request.queryParameters["name"]
                val universities = if (name == null) {
                    service.getAll()
                } else {
                    service.findByName(name)
                }

                call.respond(HttpStatusCode.OK, universities)
            }
        }
    }


    fun byId() {
        route.route(path) {
            /**
             * Get a single skill
             * @path id The ID of the skill
             * @response 404 The skill was not found
             * @response 200 [SkillResponseDTO] The skill
             * @tag Skill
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
             * Update an existing skill
             * @body application/json [SkillUpdateDTO] The update data
             * @response 200 [SkillResponseDTO] Skill updated
             * @response 400 The update request was empty or invalid
             * @tag Skill
             */
            authenticate {
                patch {
                    val request = call.receive<SkillUpdateDTO>()
                    val updatedDTO = service.update(request)

                    call.respond(HttpStatusCode.OK, updatedDTO)
                }
            }
        }
    }


    fun delete() {
        route.route(path) {
            /**
             * Delete a single skill
             * @path id The ID of the skill
             * @response 404 The skill was not found
             * @response 200 The skill was deleted
             * @tag Skill
             */
            authenticate {
                delete("/{id}") {
                    requireRole(Role.ADMIN)
                    call.deleteById(
                        entityName = entityName,
                        delete = service::delete
                    )
                }
            }
        }
    }
}