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

    override suspend fun getCurrentUser(): UserProfileDTO? {
        return try {
            val response = client.get("$baseUrl/me")

            response.body()
        } catch (e: Exception) {
            Log.e("UserProfileApi", "Failed to load current user", e)
            null
        }
    }

    override suspend fun searchUsers(
        query: String?,
        page: Int,
        size: Int,
        filters: UserProfileFilterDTO
    ): List<UserProfileDTO>? {
        return try {
            val body = filters.toJsonObject()

            Log.d("filter-body", body.toString())

            val response = client.post(profileUrl) {
                contentType(ContentType.Application.Json)
                setBody(body)

                query?.let { parameter("query", it) }
                parameter("page", page)
                parameter("size", size)
            }

            Log.d("filter-body", response.toString())

            response.body<List<UserProfileDTO>>()
        } catch (e: Exception) {
            Log.d("filter-body","Search users failed: ${e.message}")
            null
        }
    }

    /*use as register*/
    override suspend fun createUser(request: CreateUserDTO): UserProfileDTO =
        client.post(usersUrl) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    override suspend fun updateUser(request: UpdateUserDTO): UserDTO? {
        return try {
            val response = client.patch(usersUrl) {
                contentType(ContentType.Application.Json)
                setBody(request)
            }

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