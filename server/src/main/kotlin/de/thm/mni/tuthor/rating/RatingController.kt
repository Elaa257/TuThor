package de.thm.mni.tuthor.rating

import de.thm.mni.tuthor.templates.*
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.*

class RatingController(val route: Route) {

    private val service = RatingService()
    private val path = "/ratings"
    private val entityName = "Rating"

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
             * Create a new rating
             * @body application/json [RatingCreateDTO] The rating data
             * @response 201 [RatingResponseDTO] Rating created
             * @response 400 The request was invalid
             * @tag Rating
             */
            post {
                val requestDTO = call.receive<RatingCreateDTO>()
                val createdDTO = service.create(requestDTO)

                call.respond(HttpStatusCode.Created, createdDTO)
            }
        }
    }


    fun getAll() {
        route.route(path) {
            /**
             * Get all ratings, optionally filtered by name
             * @response 200 [RatingResponseDTO] A list of all ratings
             * @tag Rating
             */
            get {
                val name = call.request.queryParameters["name"]
                val universities =
                    service.getAll()


                call.respond(HttpStatusCode.OK, universities)
            }
        }
    }


    fun byId() {
        route.route(path) {
            /**
             * Get a single rating
             * @path id The ID of the rating
             * @response 404 The rating was not found
             * @response 200 [RatingResponseDTO] The rating
             * @tag Rating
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
             * Update an existing rating
             * @body application/json [RatingUpdateDTO] The update data
             * @response 200 [RatingResponseDTO] Rating updated
             * @response 400 The update request was empty or invalid
             * @tag Rating
             */
            patch {
                val request = call.receive<RatingUpdateDTO>()
                val updatedDTO = service.update(request)

                call.respond(HttpStatusCode.OK, updatedDTO)
            }
        }
    }


    fun delete() {
        route.route(path) {
            /**
             * Delete a single rating
             * @path id The ID of the rating
             * @response 404 The rating was not found
             * @response 200 The rating was deleted
             * @tag Rating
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
