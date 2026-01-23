package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.baseUrl
import de.thm.mni.tuthor.client
import de.thm.mni.tuthor.dto.CreateUserDTO
import de.thm.mni.tuthor.dto.UpdateUserDTO
import de.thm.mni.tuthor.dto.UserDTO
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType

class KtorUserApi : UserApi {

    private val usersUrl =  "$baseUrl/users"
    private val profileUrl = "$baseUrl/user-profile"

    override suspend fun getUser(id: Int): UserDTO? =
        client.get("$profileUrl/$id").body()


    override suspend fun getCurrentUser(): UserDTO {
        TODO("Not yet implemented")
    }

    override suspend fun searchUsers(
        query: String?,
        page: Int,
        size: Int
    ): List<UserDTO> {
        TODO("Not yet implemented")
    }

    /*use as register*/
    override suspend fun createUser(request: CreateUserDTO): UserDTO =
        client.post(usersUrl) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    override suspend fun updateUser(request: UpdateUserDTO): UserDTO? =
        client.patch(usersUrl) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    override suspend fun deleteUser(id: Int): Boolean {
        val response = client.delete("$usersUrl/$id")
        return response.status == HttpStatusCode.OK
    }
}