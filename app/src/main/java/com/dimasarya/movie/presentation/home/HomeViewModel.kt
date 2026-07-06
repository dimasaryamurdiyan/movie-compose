package com.dimasarya.movie.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dimasarya.movie.domain.model.Movie
import com.dimasarya.movie.domain.usecase.GetNowPlayingMoviesUseCase
import com.dimasarya.movie.domain.usecase.GetPopularMoviesUseCase
import com.dimasarya.movie.domain.usecase.GetTopRatedMoviesUseCase
import com.dimasarya.movie.domain.usecase.ObserveFavoriteIdsUseCase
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
class HomeViewModel @Inject constructor(
    private val getPopularMovies: GetPopularMoviesUseCase,
    private val getTopRatedMovies: GetTopRatedMoviesUseCase,
    private val getNowPlayingMovies: GetNowPlayingMoviesUseCase,
    private val observeFavoriteIds: ObserveFavoriteIdsUseCase,
    private val toggleFavoriteMovie: ToggleFavoriteMovieUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHome()
        observeFavorites()
    }

    fun loadHome() {
        _uiState.value = HomeUiState()
        viewModelScope.launch {
            val popular = async { loadSection { getPopularMovies() } }
            val topRated = async { loadSection { getTopRatedMovies() } }
            val nowPlaying = async { loadSection { getNowPlayingMovies() } }
            _uiState.update {
                it.copy(
                    popular = popular.await(),
                    topRated = topRated.await(),
                    nowPlaying = nowPlaying.await()
                )
            }
        }
    }

    fun retryPopular() {
        retrySection(
            markLoading = { state -> state.copy(popular = MovieSectionUiState.Loading) },
            applyResult = { state, result -> state.copy(popular = result) },
            loader = { getPopularMovies() }
        )
    }

    fun retryTopRated() {
        retrySection(
            markLoading = { state -> state.copy(topRated = MovieSectionUiState.Loading) },
            applyResult = { state, result -> state.copy(topRated = result) },
            loader = { getTopRatedMovies() }
        )
    }

    fun retryNowPlaying() {
        retrySection(
            markLoading = { state -> state.copy(nowPlaying = MovieSectionUiState.Loading) },
            applyResult = { state, result -> state.copy(nowPlaying = result) },
            loader = { getNowPlayingMovies() }
        )
    }

    fun toggleFavorite(movie: Movie) {
        viewModelScope.launch {
            runCatching { toggleFavoriteMovie(movie) }
                .onSuccess { toggledMovie ->
                    _uiState.update { state ->
                        state.copy(
                            popular = state.popular.updateMovie(toggledMovie),
                            topRated = state.topRated.updateMovie(toggledMovie),
                            nowPlaying = state.nowPlaying.updateMovie(toggledMovie),
                            favoriteError = null
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update { it.copy(favoriteError = throwable.message ?: "Unable to update favorite") }
                }
        }
    }

    private fun retrySection(
        markLoading: (HomeUiState) -> HomeUiState,
        applyResult: (HomeUiState, MovieSectionUiState) -> HomeUiState,
        loader: suspend () -> List<Movie>
    ) {
        _uiState.update(markLoading)
        viewModelScope.launch {
            val result = loadSection(loader)
            _uiState.update { state -> applyResult(state, result) }
        }
    }

    private fun observeFavorites() {
        observeFavoriteIds()
            .catch { }
            .collectIn(viewModelScope) { favoriteIds ->
                _uiState.update { state ->
                    state.copy(
                        popular = state.popular.applyFavoriteIds(favoriteIds),
                        topRated = state.topRated.applyFavoriteIds(favoriteIds),
                        nowPlaying = state.nowPlaying.applyFavoriteIds(favoriteIds)
                    )
                }
            }
    }

    private suspend fun loadSection(loader: suspend () -> List<Movie>): MovieSectionUiState {
        return runCatching { loader() }
            .fold(
                onSuccess = { movies ->
                    if (movies.isEmpty()) MovieSectionUiState.Empty else MovieSectionUiState.Content(movies)
                },
                onFailure = { MovieSectionUiState.Error(it.message ?: "Unable to load movies") }
            )
    }
}

private fun kotlinx.coroutines.flow.Flow<Set<Int>>.collectIn(
    scope: kotlinx.coroutines.CoroutineScope,
    action: suspend (Set<Int>) -> Unit
) {
    scope.launch {
        collect(action)
    }
}

private fun MovieSectionUiState.updateMovie(movie: Movie): MovieSectionUiState {
    return if (this is MovieSectionUiState.Content) {
        copy(movies = movies.map { if (it.id == movie.id) movie else it })
    } else {
        this
    }
}

private fun MovieSectionUiState.applyFavoriteIds(favoriteIds: Set<Int>): MovieSectionUiState {
    return if (this is MovieSectionUiState.Content) {
        copy(movies = movies.map { it.copy(isFavorite = it.id in favoriteIds) })
    } else {
        this
    }
}
