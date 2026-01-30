package de.thm.mni.tuthor.user.userProfile

import de.thm.mni.tuthor.auth.getAuthenticatedUser
import de.thm.mni.tuthor.auth.requireSameIdOrAdmin
import de.thm.mni.tuthor.user.basic.UserRepo
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.plugins.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import de.thm.mni.tuthor.skills.models.SkillResponseDTO
import de.thm.mni.tuthor.course.models.CourseResponseDTO
import de.thm.mni.tuthor.sessions.models.SessionResponseDTO

class UserProfileController(private val route : Route) {
    private val path = "/user-profile"
    private val service = UserProfileService(UserRepo())


    fun routes() {
        getFullUserInfo()
        patchUserInfo()
        getFilteredUsers()
        getCurrentUser( )
    }

    fun getCurrentUser() {
        route.route("/me") {
            authenticate {
                get() {
                    val user = getAuthenticatedUser()
                    val response = service.getUserProfile(user.id)
                    call.respond(HttpStatusCode.OK, response)
                }
            }
        }
    }

    fun getFilteredUsers() {
        /**
         * Filter user profiles by courses, skills, hourly rate, universities and fields of study.
         * Returns users tuThoring in the set skills or courses with each of the other filters applied as a logical and.
         *
         * @response 200 [List<UserProfileResponseDTO>] containing the fitting users
         * @response 400 Bad request
         * @tag UserProfile
         * */

            route.route(path) {
                authenticate{
                post {
                    val filters = call.receive<UserProfileFilterDTO>()
                    val queries = call.request.queryParameters
                    val user = getAuthenticatedUser()
                    val response = service.getByFilters(filters, queries["query"], user)
                    call.respond(HttpStatusCode.OK, response)
                }
            }
        }
    }
    fun getFullUserInfo() {
        route.route(path) {
            /**
             * Get all relevant information for a user's profile
             * @path userId The ID of the relevant user
             * @response 200 [UserProfileResponseDTO] was sent
             * @response 400 Bad request
             * @tag UserProfile
             * */
            get("/{userId}") {
                val id = call.parameters["userId"]?.toInt() ?: throw BadRequestException("Bad Request: Id missing")
                val user = service.getUserProfile(id)
                call.respond(HttpStatusCode.OK, user)
            }
            /**
             * Get all relevant courses for a user
             * @path userId The ID of the relevant user
             * @response 200  [CourseResponseDTO] List of courses was sent
             * @response 400 Bad request
             * @tag UserProfile
             * */
            get("/{userId}/courses") {
                val id = call.parameters["userId"]?.toInt() ?: throw BadRequestException("Bad Request: Id missing")
                val courses = service.getAllCourses(id)
                call.respond(HttpStatusCode.OK, courses)

            }
            /**
             * Get all relevant skills for a user
             * @path userId The ID of the relevant user
             * @response 200 [SkillResponseDTO] List of courses was sent
             * @response 400 Bad request
             * @tag UserProfile
             * */
            get("/{userId}/skills") {
                val id = call.parameters["userId"]?.toInt() ?: throw BadRequestException("Bad Request: Id missing")
                val skills = service.getAllSkills(id)
                call.respond(HttpStatusCode.OK, skills)

            }
            /**
             * Get all free Sessions for a TuThor
             * @path userId The ID of the relevant user
             * @response 200 [SessionResponseDTO] List of courses was sent
             * @response 400 Bad request
             * @tag UserProfile
             * */
            get("/{userId}/sessions"){
                val id = call.parameters["userId"]?.toInt() ?: throw BadRequestException("Bad Request: Id missing")
                val sessions = service.getFreeSessions(id)
                call.respond(HttpStatusCode.OK, sessions)
            }
        }
    }
    fun patchUserInfo() {
        route.route("$path/{userId}") {
            authenticate {
                /**
                 * Get all relevant information for a user's profile
                 * @path id The ID of the relevant user
                 * @body application/json [UserSkillsDTO] The new list of Skills for the user
                 * @response 200 [UserProfileResponseDTO] was sent
                 * @response 400 Bad request
                 * @tag UserProfile
                 * */
                patch("/skills") {
                    val newSkillList = call.receive<UserSkillsDTO>().skills
                    val userId =
                        call.parameters["userId"]?.toInt() ?: throw BadRequestException("Bad Request: Id missing")
                    requireSameIdOrAdmin(listOf(userId))
                    val responseDTO = service.syncUserSkills(userId, newSkillList)
                    call.respond(HttpStatusCode.OK, responseDTO)
                }
                /**
                 * Get all relevant information for a user's profile
                 * @path id The ID of the relevant user
                 * @body application/json [UserCoursesDTO] The new list of Skills for the user
                 * @response 200 [UserProfileResponseDTO] was sent
                 * @response 400 Bad request
                 * @tag UserProfile
                 * */
                patch("/courses") {
                    val newCoursesList = call.receive<UserCoursesDTO>().courses
                    val userId =
                        call.parameters["userId"]?.toInt() ?: throw BadRequestException("Bad Request: Id missing")

                    requireSameIdOrAdmin(listOf(userId))

                    val responseDTO = service.syncUserCourses(userId, newCoursesList)
                    call.respond(HttpStatusCode.OK, responseDTO)
                }

            }
        }
    }

    }
