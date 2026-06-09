package com.project.moviemania.data.api

import androidx.paging.PagingSource
import androidx.paging.PagingState

// Generic paging source — fetch halaman berikutnya dari TMDB saat scroll
class TmdbPagingSource<T : Any>(
    private val fetchPage: suspend (page: Int) -> PageResult<T>
) : PagingSource<Int, T>() {

    data class PageResult<T>(
        val items: List<T>,
        val currentPage: Int,
        val totalPages: Int
    )

    override fun getRefreshKey(state: PagingState<Int, T>): Int? {
        return state.anchorPosition?.let { pos ->
            state.closestPageToPosition(pos)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(pos)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, T> {
        val page = params.key ?: 1
        return try {
            val result = fetchPage(page)
            LoadResult.Page(
                data = result.items,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (page >= result.totalPages) null else page + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}
