package com.dimasarya.movie.presentation.favorite

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dimasarya.movie.domain.usecase.ObserveFavoriteMoviesUseCase
import com.dimasarya.movie.domain.usecase.RemoveFavoriteMovieUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoriteViewModel @Inject constructor(
    private val observeFavoriteMovies: ObserveFavoriteMoviesUseCase,
    private val removeFavoriteMovie: RemoveFavoriteMovieUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoriteUiState())
    val uiState: StateFlow<FavoriteUiState> = _uiState.asStateFlow()

    init {
        observeFavorites()
    }

    fun observeFavorites() {
        observeFavoriteMovies()
            .catch { throwable ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = throwable.message ?: "Unable to load favorites"
                    )
                }
            }
            .collectIn(viewModelScope) { movies ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        movies = movies,
                        error = null
                    )
                }
            }
    }

    fun removeFavorite(movieId: Int) {
        viewModelScope.launch {
            runCatching { removeFavoriteMovie(movieId) }
                .onSuccess { _uiState.update { it.copy(removeError = null) } }
                .onFailure { throwable ->
                    _uiState.update { it.copy(removeError = throwable.message ?: "Unable to remove favorite") }
                }
        }
    }
}

private fun <T> kotlinx.coroutines.flow.Flow<T>.collectIn(
    scope: kotlinx.coroutines.CoroutineScope,
    action: suspend (T) -> Unit
) {
    scope.launch {
        collect(action)
    }
}
