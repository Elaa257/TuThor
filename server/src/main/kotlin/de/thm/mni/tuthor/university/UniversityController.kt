package de.thm.mni.tuthor.university

import de.thm.mni.tuthor.auth.Role
import de.thm.mni.tuthor.auth.requireRole
import de.thm.mni.tuthor.helpers.deleteById
import de.thm.mni.tuthor.helpers.getById
import de.thm.mni.tuthor.university.models.UniversityCreateDTO
import de.thm.mni.tuthor.university.models.UniversityUpdateDTO
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

class UniversityController(val route: Route) {

    private val service = UniversityService()
    private val path = "/universities"
    private val entityName = "University"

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
                 * Create a new university
                 * @body application/json [UniversityCreateDTO] The university data
                 * @response 201 [de.thm.mni.tuthor.university.models.UniversityResponseDTO] University created
                 * @response 400 The request was invalid
                 * @tag University
                 */
                post {
                    requireRole(Role.ADMIN)
                    val requestDTO = call.receive<UniversityCreateDTO>()
                    val createdDTO = service.create(requestDTO)

                    call.respond(HttpStatusCode.Created, createdDTO)
                }
            }
        }
    }


    fun getAll() {
        route.route(path) {
            /**
             * Get all universities
             * @query name Filter universities by name
             * @response 200 [de.thm.mni.tuthor.university.models.UniversityResponseDTO] A list of universities
             * @tag University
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
             * Get a single university
             * @path id The ID of the university
             * @response 404 The university was not found
             * @response 200 [de.thm.mni.tuthor.university.models.UniversityResponseDTO] The university
             * @tag University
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
                 * Update an existing university
                 * @body application/json [UniversityUpdateDTO] The update data
                 * @response 200 [de.thm.mni.tuthor.university.models.UniversityResponseDTO] University updated
                 * @response 400 The update request was empty or invalid
                 * @tag University
                 */
                patch {
                    requireRole(Role.ADMIN)
                    val request = call.receive<UniversityUpdateDTO>()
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
                 * Delete a single university
                 * @path id The ID of the university
                 * @response 404 The university was not found
                 * @response 200 The university was deleted
                 * @tag University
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
