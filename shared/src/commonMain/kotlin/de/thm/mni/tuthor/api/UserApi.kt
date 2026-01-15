package de.thm.mni.tuthor.api

import de.thm.mni.tuthor.types.User

/*TODO: replace?*/
interface UserApi {
    suspend fun searchUsers(
        query: String?,
        page: Int,
        size: Int
    ): List<User>
}
