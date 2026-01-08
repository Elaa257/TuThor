package de.thm.mni.tuthor.university

import de.thm.mni.tuthor.templates.*
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.*

class UniversityController(val route: Route) {

    private val service = UniversityService()
    private val path = "/universities"
    private val entityName = "University"

    fun routes() {
        createUniversity()
        getUniversities()
        byId()
        updateUniversity()
        deleteUniversity()
    }


    fun createUniversity() {
        route.route(path) {
            /**
             * Create a new university
             * @body application/json [UniversityCreateDTO] The university data
             * @response 201 [UniversityResponseDTO] University created
             * @response 400 The request was invalid
             * @tag University
             */
            post {
                val requestDTO = call.receive<UniversityCreateDTO>()
                val createdDTO = service.create(requestDTO)

                call.respond(HttpStatusCode.Created, createdDTO)
            }
        }
    }


    fun getUniversities() {
        route.route(path) {
            /**
             * Get all universities
             * @query name Filter universities by name
             * @response 200 [UniversityResponseDTO] A list of universities
             * @tag University
             */
            get {
                val name = call.request.queryParameters["name"]
                val universities = if (name == null) {
                    service.getAllUniversities()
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
             * @response 200 [UniversityResponseDTO] The university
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


    fun updateUniversity() {
        route.route(path) {
            /**
             * Update an existing university
             * @body application/json [UniversityUpdateDTO] The update data
             * @response 200 [UniversityResponseDTO] University updated
             * @response 400 The update request was empty or invalid
             * @tag University
             */
            patch {
                val request = call.receive<UniversityUpdateDTO>()
                val updatedDTO = service.update(request)

                call.respond(HttpStatusCode.OK, updatedDTO)
            }
        }
    }


    fun deleteUniversity() {
        route.route(path) {
            /**
             * Delete a single university
             * @path id The ID of the university
             * @response 404 The university was not found
             * @response 200 The university was deleted
             * @tag University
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
