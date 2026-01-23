package de.thm.mni.tuthor.api

import android.util.Log
import de.thm.mni.tuthor.AuthManager
import de.thm.mni.tuthor.baseUrl
import de.thm.mni.tuthor.client
import de.thm.mni.tuthor.dto.CreateUserDTO
import de.thm.mni.tuthor.dto.UpdateUserDTO
import de.thm.mni.tuthor.dto.UserCoursesDTO
import de.thm.mni.tuthor.dto.UserDTO
import de.thm.mni.tuthor.dto.UserProfileDTO
import de.thm.mni.tuthor.dto.UserProfileFilterDTO
import de.thm.mni.tuthor.dto.UserSkillsDTO
import de.thm.mni.tuthor.types.FieldOfStudy
import de.thm.mni.tuthor.types.Module
import de.thm.mni.tuthor.types.Skill
import de.thm.mni.tuthor.types.University
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType

class KtorUserApi : UserApi {

    private val usersUrl =  "$baseUrl/users"
    private val profileUrl = "$baseUrl/user-profile"

    override suspend fun getUser(id: Int): UserProfileDTO? =
        client.get("$profileUrl/$id").body()


    /*
    override suspend fun getCurrentUser(): UserDTO? {
        return try {
            client.get(profileUrl) {
                contentType(ContentType.Application.Json)
                AuthManager.token?.let { token ->
                    header(HttpHeaders.Authorization, "Bearer $token")
                }
            }.body()
        } catch (e: Exception) {
            println("Fetch current user failed: ${e.message}")
            null
        }
    }*/

    override suspend fun getCurrentUser(): UserProfileDTO {
        return UserProfileDTO(
            user = UserDTO(
                id = 6,
                name = "Max Mustermann",
                email = "max@example.com",
                university = University(1, "THM - Technische Hochschule Mittelhessen"),
                fieldOfStudy = FieldOfStudy(1, "Informatik"),
                hourlyRate = 20
            ),
            skills = listOf(Skill(1, "Kotlin"), Skill(2, "SQL")),
            courses = listOf(
                Module(1, "Programmieren 1"),
                Module(2, "Datenbanken"),
                Module(3, "Diskrete Mathematik")
            )
        )
    }


    override suspend fun searchUsers(
        query: String?,
        page: Int,
        size: Int,
        filters: UserProfileFilterDTO?
    ): List<UserProfileDTO> {
        return client.get(usersUrl) {
            contentType(ContentType.Application.Json)

            setBody(filters ?: UserProfileFilterDTO())

            query?.let { parameter("query", it) }
            parameter("page", page)
            parameter("size", size)
        }.body()
    }

    /*use as register*/
    override suspend fun createUser(request: CreateUserDTO): UserProfileDTO =
        client.post(usersUrl) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    override suspend fun updateUser(request: UpdateUserDTO): UserDTO? {
        return try {
            Log.d("ProfileViewModel", "tryAPi")

            val response = client.patch(usersUrl) {
                contentType(ContentType.Application.Json)
                setBody(request)
            }

            Log.d("ProfileViewModel", "STATUS: ${response.status}")
            Log.d("ProfileViewModel", "BODY RAW: ${response.bodyAsText()}")

            response.body<UserDTO>()
        } catch (e: Exception) {
            Log.d("ProfileViewModel","Update user failed: ${e.message}")
            null
        }
    }


    // PATCH Skills
    override suspend fun patchUserSkills(userId: Int, skills: List<Int>): UserProfileDTO? {
        return try {
            val response = client.patch("$profileUrl/$userId/skills") {
                contentType(ContentType.Application.Json)
                AuthManager.token?.let { token ->
                    header(HttpHeaders.Authorization, "Bearer $token")
                }
                setBody(UserSkillsDTO(skills))
            }

            Log.d("ProfileViewModel", "STATUS: ${response.status}")
            Log.d("ProfileViewModel", "BODY RAW: ${response.bodyAsText()}")

            response.body<UserProfileDTO>()
        } catch (e: Exception) {
            println("patchUserSkills failed: ${e.message}")
            null
        }
    }

    // PATCH Courses
    override suspend fun patchUserCourses(userId: Int, courses: List<Int>): UserProfileDTO? {
        return try {
            client.patch("$profileUrl/$userId/courses") {
                contentType(ContentType.Application.Json)
                AuthManager.token?.let { token ->
                    header(HttpHeaders.Authorization, "Bearer $token")
                }
                setBody(UserCoursesDTO(courses))
            }.body()
        } catch (e: Exception) {
            println("patchUserCourses failed: ${e.message}")
            null
        }
    }

    override suspend fun deleteUser(id: Int): Boolean {
        val response = client.delete("$usersUrl/$id")
        return response.status == HttpStatusCode.OK
    }
}