package com.project.moviemania.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.project.moviemania.data.api.TmdbApi
import com.project.moviemania.data.api.TmdbPagingSource
import com.project.moviemania.data.local.FavoriteDao
import com.project.moviemania.data.local.FavoriteEntity
import com.project.moviemania.data.model.HomeHeader
import com.project.moviemania.data.model.MovieDetail
import com.project.moviemania.data.model.MovieSummary
import com.project.moviemania.data.model.Review
import com.project.moviemania.data.model.toDetail
import com.project.moviemania.data.model.toReview
import com.project.moviemania.data.model.toSummary
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import java.io.IOException
import java.net.UnknownHostException

// Lapisan data tunggal — semua akses API & database lewat sini
class MovieRepository(
    private val api: TmdbApi,
    private val favoriteDao: FavoriteDao
) {

    private var genreCache: Map<Int, String>? = null

    suspend fun fetchHomeHeader(): Result<HomeHeader> = runCatching {
        coroutineScope {
            val nowPlaying = async { api.getNowPlaying() }
            val upcoming = async { api.getUpcoming() }

            // val featured = nowPlaying.results.first()
            val nowPlayingResults = nowPlaying.await().results
            val bannerCandidates = nowPlayingResults.filter { !it.backdropPath.isNullOrBlank() }
                .ifEmpty { nowPlayingResults }
            val featured = bannerCandidates.randomOrNull()?.toSummary()
                ?: throw IllegalStateException("No featured movie available")

            HomeHeader(
                featured = featured,
                upcoming = upcoming.await().results.map { it.toSummary() }
            )
        }
    }.mapNetworkError()

    private suspend fun genreMap(): Map<Int, String> {
        genreCache?.let { return it }
        val map = api.getGenres().genres.associate { it.id to it.name }
        genreCache = map
        return map
    }

    fun topRatedMovies(): Flow<PagingData<MovieSummary>> {
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = {
                TmdbPagingSource { page ->
                    val genres = genreMap()
                    val response = api.getTopRated(page = page)
                    TmdbPagingSource.PageResult(
                        items = response.results.map { it.toSummary(genres) },
                        currentPage = response.page,
                        totalPages = response.totalPages
                    )
                }
            }
        ).flow
    }

    suspend fun getMovieDetail(movieId: Int): Result<MovieDetail> = runCatching {
        api.getMovieDetail(movieId).toDetail()
    }.mapNetworkError()

    fun movieReviews(movieId: Int): Flow<PagingData<Review>> {
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = {
                TmdbPagingSource { page ->
                    val response = api.getReviews(movieId = movieId, page = page)
                    TmdbPagingSource.PageResult(
                        items = response.results.map { it.toReview() },
                        currentPage = response.page,
                        totalPages = response.totalPages
                    )
                }
            }
        ).flow
    }

    fun observeFavorites(): Flow<List<FavoriteEntity>> = favoriteDao.observeAll()

    suspend fun isFavorite(movieId: Int): Boolean = favoriteDao.isFavorite(movieId)

    suspend fun toggleFavorite(movie: MovieDetail) {
        if (favoriteDao.isFavorite(movie.id)) {
            favoriteDao.delete(movie.id)
        } else {
            favoriteDao.insert(
                FavoriteEntity(
                    movieId = movie.id,
                    title = movie.title,
                    posterPath = movie.posterPath,
                    voteAverage = movie.voteAverage
                )
            )
        }
    }

    private fun <T> Result<T>.mapNetworkError(): Result<T> {
        return fold(
            onSuccess = { Result.success(it) },
            onFailure = { err ->
                val msg = when (err) {
                    is UnknownHostException, is IOException -> "Check your connection and try again"
                    else -> err.message ?: "Something went wrong"
                }
                Result.failure(Exception(msg, err))
            }
        )
    }
}
