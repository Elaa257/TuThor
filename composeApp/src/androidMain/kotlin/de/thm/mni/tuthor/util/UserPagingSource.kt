package de.thm.mni.tuthor.util

import androidx.paging.PagingSource
import androidx.paging.PagingState
import de.thm.mni.tuthor.api.UserApi
import de.thm.mni.tuthor.types.User

class UserPagingSource(
    private val api: UserApi,
    private val query: String?
) : PagingSource<Int, User>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, User> {
        return try {
            val page = params.key ?: 0

            val users = api.searchUsers(
                query = query.takeIf { !it.isNullOrBlank() },
                page = page,
                size = params.loadSize
            )

            LoadResult.Page(
                data = users,
                prevKey = if (page == 0) null else page - 1,
                nextKey = if (users.isEmpty()) null else page + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, User>): Int? {
        return state.anchorPosition?.let {
            state.closestPageToPosition(it)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(it)?.nextKey?.minus(1)
        }
    }
}
