package de.thm.mni.tuthor.repos

import androidx.paging.Pager
import androidx.paging.PagingConfig
import de.thm.mni.tuthor.api.UserApi
import de.thm.mni.tuthor.pager.UserPagingSource
import de.thm.mni.tuthor.repositories.UserRepository
import de.thm.mni.tuthor.types.User

class UserRepositoryImpl(private val api: UserApi) : UserRepository {

    override suspend fun searchUsers(query: String?): Pager<Int, User> {
        return Pager(
            config = PagingConfig(
                pageSize = 10,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                UserPagingSource(api, query)
            }
        )
    }

    override suspend fun getCurrentUser(): User {
        return api.getCurrentUser()
    }

    override suspend fun getUser(id: Int): User {
        return api.getUser(id)
    }

    override suspend fun updateUser() {
        return api.updateUser()
    }
}