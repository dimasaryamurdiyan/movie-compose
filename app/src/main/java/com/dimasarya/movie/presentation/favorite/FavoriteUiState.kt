package com.dimasarya.movie.presentation.favorite

import com.dimasarya.movie.domain.model.Movie

data class FavoriteUiState(
    val isLoading: Boolean = true,
    val movies: List<Movie> = emptyList(),
    val error: String? = null,
    val removeError: String? = null
) {
    val isEmpty: Boolean
        get() = !isLoading && error == null && movies.isEmpty()
}
