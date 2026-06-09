package com.project.moviemania.data.api

import com.project.moviemania.data.model.GenreListResponse
import com.project.moviemania.data.model.MovieDto
import com.project.moviemania.data.model.MoviePagedResponse
import com.project.moviemania.data.model.ReviewPagedResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApi {

    @GET("genre/movie/list")
    suspend fun getGenres(@Query("language") language: String = "en-US"): GenreListResponse

    @GET("movie/now_playing")
    suspend fun getNowPlaying(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): MoviePagedResponse

    @GET("movie/upcoming")
    suspend fun getUpcoming(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): MoviePagedResponse

    @GET("movie/top_rated")
    suspend fun getTopRated(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): MoviePagedResponse

    @GET("movie/{id}")
    suspend fun getMovieDetail(
        @Path("id") movieId: Int,
        @Query("append_to_response") append: String = "videos",
        @Query("language") language: String = "en-US"
    ): MovieDto

    @GET("movie/{id}/reviews")
    suspend fun getReviews(
        @Path("id") movieId: Int,
        @Query("page") page: Int,
        @Query("language") language: String = "en-US"
    ): ReviewPagedResponse
}
