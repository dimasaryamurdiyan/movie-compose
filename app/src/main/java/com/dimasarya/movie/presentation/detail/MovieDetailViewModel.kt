package com.dimasarya.movie.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dimasarya.movie.domain.usecase.GetMovieDetailUseCase
import com.dimasarya.movie.domain.usecase.GetMovieReviewsUseCase
import com.dimasarya.movie.domain.usecase.ObserveFavoriteMovieUseCase
import com.dimasarya.movie.domain.usecase.ToggleFavoriteMovieUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MovieDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getMovieDetail: GetMovieDetailUseCase,
    private val getMovieReviews: GetMovieReviewsUseCase,
    private val observeFavoriteMovie: ObserveFavoriteMovieUseCase,
    private val toggleFavoriteMovie: ToggleFavoriteMovieUseCase
) : ViewModel() {

    private val movieId: Int = checkNotNull(savedStateHandle["movieId"])

    private val _uiState = MutableStateFlow(MovieDetailUiState())
    val uiState: StateFlow<MovieDetailUiState> = _uiState.asStateFlow()

    init {
        loadDetail()
        observeFavorite()
    }

    fun loadDetail() {
        _uiState.value = MovieDetailUiState()
        viewModelScope.launch {
            val detail = runCatching { getMovieDetail(movieId) }
            val movie = detail.getOrNull()
            if (movie == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        detailError = detail.exceptionOrNull()?.message ?: "Unable to load movie detail",
                        reviews = ReviewSectionUiState.Empty
                    )
                }
                return@launch
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    movie = movie,
                    detailError = null
                )
            }
            loadReviews()
        }
    }

    fun loadReviews() {
        _uiState.update { it.copy(reviews = ReviewSectionUiState.Loading) }
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(reviews = loadReviewState())
            }
        }
    }

    fun toggleFavorite() {
        val movie = _uiState.value.movie ?: return
        viewModelScope.launch {
            runCatching { toggleFavoriteMovie(movie) }
                .onSuccess { toggledMovie ->
                    _uiState.update { it.copy(movie = toggledMovie, favoriteError = null) }
                }
                .onFailure { throwable ->
                    _uiState.update { it.copy(favoriteError = throwable.message ?: "Unable to update favorite") }
                }
        }
    }

    private fun observeFavorite() {
        observeFavoriteMovie(movieId)
            .catch { }
            .collectIn(viewModelScope) { favoriteMovie ->
                _uiState.update { state ->
                    val current = state.movie ?: return@update state
                    state.copy(movie = current.copy(isFavorite = favoriteMovie != null))
                }
            }
    }

    private suspend fun loadReviewState(): ReviewSectionUiState {
        return runCatching { getMovieReviews(movieId) }
            .fold(
                onSuccess = { reviews ->
                    if (reviews.isEmpty()) ReviewSectionUiState.Empty else ReviewSectionUiState.Content(reviews)
                },
                onFailure = { ReviewSectionUiState.Error(it.message ?: "Unable to load reviews") }
            )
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
