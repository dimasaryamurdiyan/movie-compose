package com.dimasarya.movie.data.remote.dto

import com.dimasarya.movie.domain.model.Movie
import com.dimasarya.movie.domain.model.MovieReview
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MovieListResponseDto(
    val results: List<MovieDto> = emptyList()
)

@Serializable
data class MovieDto(
    val id: Int = 0,
    val title: String? = null,
    val overview: String? = null,
    @SerialName("poster_path")
    val posterPath: String? = null,
    @SerialName("backdrop_path")
    val backdropPath: String? = null,
    @SerialName("release_date")
    val releaseDate: String? = null,
    @SerialName("vote_average")
    val voteAverage: Double? = null,
    @SerialName("vote_count")
    val voteCount: Int? = null
)

fun MovieDto.toDomain(isFavorite: Boolean): Movie {
    return Movie(
        id = id,
        title = title.orEmpty(),
        overview = overview.orEmpty(),
        posterPath = posterPath,
        backdropPath = backdropPath,
        releaseDate = releaseDate.orEmpty(),
        voteAverage = voteAverage ?: 0.0,
        voteCount = voteCount ?: 0,
        isFavorite = isFavorite
    )
}

@Serializable
data class MovieReviewListResponseDto(
    val results: List<MovieReviewDto> = emptyList()
)

@Serializable
data class MovieReviewDto(
    val id: String = "",
    val author: String? = null,
    val content: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("author_details")
    val authorDetails: MovieReviewAuthorDto? = null
)

@Serializable
data class MovieReviewAuthorDto(
    val rating: Double? = null
)

fun MovieReviewDto.toDomain(): MovieReview {
    return MovieReview(
        id = id,
        author = author.orEmpty(),
        content = content.orEmpty(),
        createdAt = createdAt.orEmpty(),
        rating = authorDetails?.rating
    )
}
