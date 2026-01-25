package de.thm.mni.tuthor.pager

import androidx.paging.PagingSource
import androidx.paging.PagingState
import de.thm.mni.tuthor.api.UserApi
import de.thm.mni.tuthor.dto.UserProfileFilterDTO
import de.thm.mni.tuthor.dto.toUser
import de.thm.mni.tuthor.types.TuThorFilter
import de.thm.mni.tuthor.types.User

class UserPagingSource(
    private val api: UserApi,
    private val query: String?,
    private val filter: TuThorFilter?
) : PagingSource<Int, User>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, User> {
        return try {
            val page = params.key ?: 0

            val filters = UserProfileFilterDTO(
                universities = filter?.universities?.map { it.id },
                skills = filter?.skills?.map { it.id },
                modules = filter?.modules?.map { it.id },
                fieldsOfStudy = filter?.fieldsOfStudy?.map { it.id },
                hourlyRate = filter?.hourlyRate
            )

            val userDTOS = api.searchUsers(
                query = query.takeIf { !it.isNullOrBlank() },
                page = page,
                size = params.loadSize,
                filters = filters
            )

            val users = userDTOS?.map { userDTO ->
                userDTO.toUser()
            }

            val endOfPaginationReached = if(users == null) true else users.size < params.loadSize

            LoadResult.Page(
                data = users ?: emptyList(),
                prevKey = if (page == 0) null else page - 1,
                nextKey = if (endOfPaginationReached) null else page + 1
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