package com.project.moviemania.data.model

data class MovieSummary(
    val id: Int,
    val title: String,
    val posterPath: String?,
    val backdropPath: String? = null,
    val overview: String? = null,
    val voteAverage: Double,
    val releaseDate: String?,
    val genres: List<String> = emptyList()
)

data class HomeHeader(
    val featured: MovieSummary,
    val upcoming: List<MovieSummary>
)

data class MovieDetail(
    val id: Int,
    val title: String,
    val tagline: String?,
    val overview: String?,
    val posterPath: String?,
    val backdropPath: String?,
    val voteAverage: Double,
    val runtime: Int?,
    val releaseDate: String?,
    val genres: List<String> = emptyList(),
    val trailerKey: String?
)

data class Review(
    val id: String,
    val author: String,
    val content: String,
    val rating: Double?,
    val createdAt: String?
)
