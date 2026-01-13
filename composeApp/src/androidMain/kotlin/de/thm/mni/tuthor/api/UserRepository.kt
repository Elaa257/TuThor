package de.thm.mni.tuthor.api

import androidx.paging.Pager
import androidx.paging.PagingConfig
import de.thm.mni.tuthor.types.User
import de.thm.mni.tuthor.util.UserPagingSource

class UserRepository(private val api: UserApi) {

    fun searchUsers(query: String?): Pager<Int, User> {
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
}
