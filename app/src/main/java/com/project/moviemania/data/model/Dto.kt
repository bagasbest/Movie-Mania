package com.project.moviemania.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = false)
data class GenreListResponse(
    @Json(name = "genres") val genres: List<GenreDto> = emptyList()
)

@JsonClass(generateAdapter = false)
data class GenreDto(
    @Json(name = "id") val id: Int = 0,
    @Json(name = "name") val name: String = ""
)

@JsonClass(generateAdapter = false)
data class MoviePagedResponse(
    @Json(name = "page") val page: Int = 1,
    @Json(name = "total_pages") val totalPages: Int = 1,
    @Json(name = "results") val results: List<MovieDto> = emptyList()
)

@JsonClass(generateAdapter = false)
data class ReviewPagedResponse(
    @Json(name = "page") val page: Int = 1,
    @Json(name = "total_pages") val totalPages: Int = 1,
    @Json(name = "results") val results: List<ReviewDto> = emptyList()
)

@JsonClass(generateAdapter = false)
data class MovieDto(
    @Json(name = "id") val id: Int = 0,
    @Json(name = "title") val title: String = "",
    @Json(name = "poster_path") val posterPath: String? = null,
    @Json(name = "backdrop_path") val backdropPath: String? = null,
    @Json(name = "vote_average") val voteAverage: Double = 0.0,
    @Json(name = "release_date") val releaseDate: String? = null,
    @Json(name = "overview") val overview: String? = null,
    @Json(name = "tagline") val tagline: String? = null,
    @Json(name = "runtime") val runtime: Int? = null,
    @Json(name = "genre_ids") val genreIds: List<Int> = emptyList(),
    @Json(name = "genres") val genres: List<GenreDto> = emptyList(),
    @Json(name = "videos") val videos: VideosResponse? = null
)

@JsonClass(generateAdapter = false)
data class VideosResponse(
    @Json(name = "results") val results: List<VideoDto> = emptyList()
)

@JsonClass(generateAdapter = false)
data class VideoDto(
    @Json(name = "key") val key: String = "",
    @Json(name = "site") val site: String = "",
    @Json(name = "type") val type: String = ""
)

@JsonClass(generateAdapter = false)
data class ReviewDto(
    @Json(name = "id") val id: String = "",
    @Json(name = "author") val author: String = "",
    @Json(name = "content") val content: String = "",
    @Json(name = "author_details") val authorDetails: AuthorDetailsDto? = null,
    @Json(name = "created_at") val createdAt: String? = null
)

@JsonClass(generateAdapter = false)
data class AuthorDetailsDto(
    @Json(name = "rating") val rating: Double? = null
)

fun MovieDto.toSummary(genreMap: Map<Int, String> = emptyMap()) = MovieSummary(
    id = id,
    title = title,
    posterPath = posterPath,
    backdropPath = backdropPath,
    overview = overview,
    voteAverage = voteAverage,
    releaseDate = releaseDate,
    genres = resolveGenreNames(genreMap)
)

private fun MovieDto.resolveGenreNames(genreMap: Map<Int, String>): List<String> {
    if (genres.isNotEmpty()) return genres.map { it.name }
    return genreIds.mapNotNull { genreMap[it] }
}

fun MovieDto.toDetail() = MovieDetail(
    id = id,
    title = title,
    tagline = tagline,
    overview = overview,
    posterPath = posterPath,
    backdropPath = backdropPath,
    voteAverage = voteAverage,
    runtime = runtime,
    releaseDate = releaseDate,
    genres = resolveGenreNames(emptyMap()),
    trailerKey = videos?.results?.pickYoutubeTrailerKey()
)

private fun List<VideoDto>.pickYoutubeTrailerKey(): String? {
    val youtubeVideos = filter { it.site.equals("YouTube", ignoreCase = true) && it.key.isNotBlank() }
    val priority = listOf("Trailer", "Teaser", "Clip", "Featurette")
    for (type in priority) {
        youtubeVideos.firstOrNull { it.type.equals(type, ignoreCase = true) }?.let { return it.key }
    }
    return youtubeVideos.firstOrNull()?.key
}

fun ReviewDto.toReview() = Review(
    id = id,
    author = author,
    content = content,
    rating = authorDetails?.rating,
    createdAt = createdAt
)
