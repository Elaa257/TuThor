package de.thm.mni.tuthor.skills

import de.thm.mni.tuthor.auth.Role
import de.thm.mni.tuthor.auth.requireRole
import de.thm.mni.tuthor.helpers.deleteById
import de.thm.mni.tuthor.helpers.getById
import de.thm.mni.tuthor.skills.models.SkillCreateDTO
import de.thm.mni.tuthor.skills.models.SkillUpdateDTO
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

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

            authenticate {
                /**
                 * Create a new skill
                 * @body application/json [de.thm.mni.tuthor.skills.models.SkillCreateDTO] The skill data
                 * @response 201 [de.thm.mni.tuthor.skills.models.SkillResponseDTO] Skill created
                 * @response 400 The request was invalid
                 * @tag Skill
                 */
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
             * Get all skills
             * @query name Filter skills by name
             * @response 200 [de.thm.mni.tuthor.skills.models.SkillResponseDTO] A list of skills
             * @tag Skill
             */
            get {
                
                val skills = service.getAll()
                call.respond(HttpStatusCode.OK, skills)
            }
        }
    }


    fun byId() {
        route.route(path) {
            /**
             * Get a single skill
             * @path id The ID of the skill
             * @response 404 The skill was not found
             * @response 200 [de.thm.mni.tuthor.skills.models.SkillResponseDTO] The skill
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

            authenticate {
                /**
                 * Update an existing skill
                 * @body application/json [de.thm.mni.tuthor.skills.models.SkillUpdateDTO] The update data
                 * @response 200 [de.thm.mni.tuthor.skills.models.SkillResponseDTO] Skill updated
                 * @response 400 The update request was empty or invalid
                 * @tag Skill
                 */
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

            authenticate {
                /**
                 * Delete a single skill
                 * @path id The ID of the skill
                 * @response 404 The skill was not found
                 * @response 200 The skill was deleted
                 * @tag Skill
                 */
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