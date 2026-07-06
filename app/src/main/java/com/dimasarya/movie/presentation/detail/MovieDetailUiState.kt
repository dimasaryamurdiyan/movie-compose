package com.dimasarya.movie.presentation.detail

import com.dimasarya.movie.domain.model.Movie
import com.dimasarya.movie.domain.model.MovieReview

data class MovieDetailUiState(
    val isLoading: Boolean = true,
    val movie: Movie? = null,
    val detailError: String? = null,
    val reviews: ReviewSectionUiState = ReviewSectionUiState.Loading,
    val favoriteError: String? = null
)

sealed interface ReviewSectionUiState {
    data object Loading : ReviewSectionUiState
    data class Content(val reviews: List<MovieReview>) : ReviewSectionUiState
    data object Empty : ReviewSectionUiState
    data class Error(val message: String) : ReviewSectionUiState
}
