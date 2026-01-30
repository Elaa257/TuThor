package de.thm.mni.tuthor.fieldOfStudy

import de.thm.mni.tuthor.auth.Role
import de.thm.mni.tuthor.auth.requireRole
import de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudyCreateDTO
import de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudyUpdateDTO
import de.thm.mni.tuthor.helpers.deleteById
import de.thm.mni.tuthor.helpers.getById
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

class FieldOfStudyController(val route: Route) {

    private val service = FieldOfStudyService()
    private val path = "/fields-of-study"
    private val entityName = "FieldOfStudy"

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
                 * Create a new field of study
                 * @body application/json [de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudyCreateDTO] The field of study data
                 * @response 201 [de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudyResponseDTO] FieldOfStudy created
                 * @response 400 The request was invalid
                 * @tag FieldOfStudy
                 */
                post {
                    requireRole(Role.ADMIN)

                    val requestDTO = call.receive<FieldOfStudyCreateDTO>()
                    val createdDTO = service.create(requestDTO)

                    call.respond(HttpStatusCode.Created, createdDTO)
                }
            }
        }
    }


    fun getAll() {
        route.route(path) {
            /**
             * Get all fields of study
             * @query name Filter fields of study by name
             * @response 200 [de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudyResponseDTO] A list of fields of study
             * @tag FieldOfStudy
             */
            get {
                val name = call.request.queryParameters["name"]
                val fieldsOfStudy = if (name == null) {
                    service.getAll()
                } else {
                    service.findByName(name)
                }

                call.respond(HttpStatusCode.OK, fieldsOfStudy)
            }
        }
    }


    fun byId() {
        route.route(path) {
            /**
             * Get a single field of study
             * @path id The ID of the field of study
             * @response 404 The field of study was not found
             * @response 200 [de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudyResponseDTO] The field of study
             * @tag FieldOfStudy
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
                 * Update an existing field of study
                 * @body application/json [de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudyUpdateDTO] The update data
                 * @response 200 [de.thm.mni.tuthor.fieldOfStudy.models.FieldOfStudyResponseDTO] FieldOfStudy updated
                 * @response 400 The update request was empty or invalid
                 * @tag FieldOfStudy
                 */

                patch {
                    requireRole(Role.ADMIN)

                    val request = call.receive<FieldOfStudyUpdateDTO>()
                    val updatedDTO = service.update(request)

                    call.respond(HttpStatusCode.OK, updatedDTO)
                }
            }
        }
    }


    fun delete() {
        route.route(path) {
            /**
             * Delete a single field of study
             * @path id The ID of the field of study
             * @response 404 The field of study was not found
             * @response 200 The field of study was deleted
             * @tag FieldOfStudy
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
