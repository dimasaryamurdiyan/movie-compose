package com.dimasarya.movie.presentation.favorite

import com.dimasarya.movie.domain.model.Movie
import com.dimasarya.movie.domain.model.MovieReview
import com.dimasarya.movie.domain.repository.MovieRepository
import com.dimasarya.movie.domain.usecase.ObserveFavoriteMoviesUseCase
import com.dimasarya.movie.domain.usecase.RemoveFavoriteMovieUseCase
import com.dimasarya.movie.testing.MainDispatcherRule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FavoriteViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun observeFavorites_whenSavedFavoritesExist_showsFavorites() = runTest {
        val repository = FakeMovieRepository(initialFavorites = listOf(movie(1), movie(2)))
        val viewModel = viewModel(repository)

        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertEquals(listOf(movie(1), movie(2)), state.movies)
        assertEquals(null, state.error)
    }

    @Test
    fun observeFavorites_whenNoFavorites_showsEmptyState() = runTest {
        val repository = FakeMovieRepository(initialFavorites = emptyList())
        val viewModel = viewModel(repository)

        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertTrue(state.isEmpty)
    }

    @Test
    fun removeFavorite_deletesFavoriteFromState() = runTest {
        val repository = FakeMovieRepository(initialFavorites = listOf(movie(1), movie(2)))
        val viewModel = viewModel(repository)

        viewModel.removeFavorite(1)

        assertEquals(listOf(movie(2)), viewModel.uiState.value.movies)
    }

    private fun viewModel(repository: FakeMovieRepository): FavoriteViewModel {
        return FavoriteViewModel(
            observeFavoriteMovies = ObserveFavoriteMoviesUseCase(repository),
            removeFavoriteMovie = RemoveFavoriteMovieUseCase(repository)
        )
    }
}

private class FakeMovieRepository(
    initialFavorites: List<Movie>
) : MovieRepository {
    private val favorites = MutableStateFlow(initialFavorites)

    override suspend fun getPopularMovies(): List<Movie> = emptyList()

    override suspend fun getTopRatedMovies(): List<Movie> = emptyList()

    override suspend fun getNowPlayingMovies(): List<Movie> = emptyList()

    override suspend fun getMovieDetail(movieId: Int): Movie = movie(movieId)

    override suspend fun getMovieReviews(movieId: Int): List<MovieReview> = emptyList()

    override fun observeFavoriteIds(): Flow<Set<Int>> = favorites.map { movies -> movies.map { it.id }.toSet() }

    override fun observeFavoriteMovie(movieId: Int): Flow<Movie?> {
        return favorites.map { movies -> movies.firstOrNull { it.id == movieId } }
    }

    override fun observeFavoriteMovies(): Flow<List<Movie>> = favorites

    override suspend fun toggleFavorite(movie: Movie): Movie = movie

    override suspend fun removeFavorite(movieId: Int) {
        favorites.value = favorites.value.filterNot { it.id == movieId }
    }
}

private fun movie(id: Int): Movie {
    return Movie(
        id = id,
        title = "Movie $id",
        overview = "Overview $id",
        posterPath = null,
        backdropPath = null,
        releaseDate = "2026-07-05",
        voteAverage = 8.0,
        voteCount = 10,
        isFavorite = true
    )
}
