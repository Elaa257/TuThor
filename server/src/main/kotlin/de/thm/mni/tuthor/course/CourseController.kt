package de.thm.mni.tuthor.course

import de.thm.mni.tuthor.course.models.CourseCreateDTO
import de.thm.mni.tuthor.course.models.CourseUpdateDTO
import de.thm.mni.tuthor.course.models.*
import de.thm.mni.tuthor.helpers.deleteById
import de.thm.mni.tuthor.helpers.getById
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

class CourseController(val route: Route) {

    private val service = CourseService()
    private val path = "/courses"
    private val entityName = "Course"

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
             * Create a new course
             * @body application/json [CourseCreateDTO] The course data
             * @response 201 [CourseResponseDTO] Course created
             * @response 400 The request was invalid
             * @tag Course
             */
            post {
                val requestDTO = call.receive<CourseCreateDTO>()
                val createdDTO = service.create(requestDTO)

                call.respond(HttpStatusCode.Created, createdDTO)
            }
        }
    }


    fun getAll() {
        route.route(path) {
            /**
             * Get all courses
             * @query name Filter courses by name
             * @response 200 [CourseResponseDTO] A list of courses
             * @tag Course
             */
            get {
                val name = call.request.queryParameters["name"]
                val courses = if (name == null) {
                    service.getAll()
                } else {
                    service.findByName(name)
                }

                call.respond(HttpStatusCode.OK, courses)
            }
        }
    }


    fun byId() {
        route.route(path) {
            /**
             * Get a single course
             * @path id The ID of the course
             * @response 404 The course was not found
             * @response 200 [CourseResponseDTO] The course
             * @tag Course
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
             * Update an existing course
             * @body application/json [CourseUpdateDTO] The update data
             * @response 200 [CourseResponseDTO] Course updated
             * @response 400 The update request was empty or invalid
             * @tag Course
             */
            patch {
                val request = call.receive<CourseUpdateDTO>()
                val updatedDTO = service.update(request)

                call.respond(HttpStatusCode.OK, updatedDTO)
            }
        }
    }


    fun delete() {
        route.route(path) {
            /**
             * Delete a single course
             * @path id The ID of the course
             * @response 404 The course was not found
             * @response 200 The course was deleted
             * @tag Course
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
