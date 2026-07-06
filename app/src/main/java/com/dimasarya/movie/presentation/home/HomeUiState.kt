package com.dimasarya.movie.presentation.home

import com.dimasarya.movie.domain.model.Movie

data class HomeUiState(
    val popular: MovieSectionUiState = MovieSectionUiState.Loading,
    val topRated: MovieSectionUiState = MovieSectionUiState.Loading,
    val nowPlaying: MovieSectionUiState = MovieSectionUiState.Loading,
    val favoriteError: String? = null
) {
    val isLoading: Boolean
        get() = popular is MovieSectionUiState.Loading &&
            topRated is MovieSectionUiState.Loading &&
            nowPlaying is MovieSectionUiState.Loading

    val isFullFailure: Boolean
        get() = popular is MovieSectionUiState.Error &&
            topRated is MovieSectionUiState.Error &&
            nowPlaying is MovieSectionUiState.Error
}

sealed interface MovieSectionUiState {
    data object Loading : MovieSectionUiState
    data class Content(val movies: List<Movie>) : MovieSectionUiState
    data object Empty : MovieSectionUiState
    data class Error(val message: String) : MovieSectionUiState
}
