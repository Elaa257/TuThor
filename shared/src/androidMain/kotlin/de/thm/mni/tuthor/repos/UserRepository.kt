package de.thm.mni.tuthor.repos

import androidx.paging.Pager
import androidx.paging.PagingConfig
import de.thm.mni.tuthor.api.UserApi
import de.thm.mni.tuthor.pager.UserPagingSource
import de.thm.mni.tuthor.repositories.UserRepository
import de.thm.mni.tuthor.types.User
import de.thm.mni.tuthor.util.UserMapper

class UserRepositoryImpl(
    private val api: UserApi,
    private val userMapper: UserMapper
) : UserRepository {

    override suspend fun searchUsers(query: String?): Pager<Int, User> {
        return Pager(
            config = PagingConfig(
                pageSize = 10,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                UserPagingSource(
                    api = api,
                    userMapper = userMapper,
                    query = query)
            }
        )
    }

    override suspend fun getCurrentUser(): User {
        val dto = api.getCurrentUser()

        return userMapper.map(dto)
    }

    override suspend fun getUser(id: Int): User {
        /*val dto = api.getUser(id)

        return userMapper.map(dto)*/
        TODO()
    }

    override suspend fun updateUser(user: User): User {
        /*val dto = user.toDTO()
        val updatedDTO = api.updateUser(dto)
        return userMapper.map(updatedDTO)*/
        TODO()
    }

}