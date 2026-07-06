package com.dimasarya.movie.presentation.home

import com.dimasarya.movie.domain.model.Movie
import com.dimasarya.movie.domain.model.MovieReview
import com.dimasarya.movie.domain.repository.MovieRepository
import com.dimasarya.movie.domain.usecase.GetNowPlayingMoviesUseCase
import com.dimasarya.movie.domain.usecase.GetPopularMoviesUseCase
import com.dimasarya.movie.domain.usecase.GetTopRatedMoviesUseCase
import com.dimasarya.movie.domain.usecase.ObserveFavoriteIdsUseCase
import com.dimasarya.movie.domain.usecase.ToggleFavoriteMovieUseCase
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

class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun loadHome_whenAllCategoriesSucceed_showsAllSections() = runTest {
        val repository = FakeMovieRepository(
            popular = Result.success(listOf(movie(1))),
            topRated = Result.success(listOf(movie(2))),
            nowPlaying = Result.success(listOf(movie(3)))
        )
        val viewModel = viewModel(repository)

        val state = viewModel.uiState.value

        assertEquals(listOf(movie(1)), (state.popular as MovieSectionUiState.Content).movies)
        assertEquals(listOf(movie(2)), (state.topRated as MovieSectionUiState.Content).movies)
        assertEquals(listOf(movie(3)), (state.nowPlaying as MovieSectionUiState.Content).movies)
    }

    @Test
    fun loadHome_whenAllCategoriesFail_showsFullFailure() = runTest {
        val repository = FakeMovieRepository(
            popular = Result.failure(IllegalStateException("popular failed")),
            topRated = Result.failure(IllegalStateException("top failed")),
            nowPlaying = Result.failure(IllegalStateException("now failed"))
        )
        val viewModel = viewModel(repository)

        assertTrue(viewModel.uiState.value.isFullFailure)
    }

    @Test
    fun loadHome_whenOneCategoryFails_showsPartialFailure() = runTest {
        val repository = FakeMovieRepository(
            popular = Result.success(listOf(movie(1))),
            topRated = Result.failure(IllegalStateException("top failed")),
            nowPlaying = Result.success(listOf(movie(3)))
        )
        val viewModel = viewModel(repository)

        val state = viewModel.uiState.value

        assertFalse(state.isFullFailure)
        assertTrue(state.popular is MovieSectionUiState.Content)
        assertTrue(state.topRated is MovieSectionUiState.Error)
        assertTrue(state.nowPlaying is MovieSectionUiState.Content)
    }

    @Test
    fun loadHome_whenCategoryIsEmpty_showsEmptySection() = runTest {
        val repository = FakeMovieRepository(
            popular = Result.success(emptyList()),
            topRated = Result.success(listOf(movie(2))),
            nowPlaying = Result.success(listOf(movie(3)))
        )
        val viewModel = viewModel(repository)

        assertTrue(viewModel.uiState.value.popular is MovieSectionUiState.Empty)
    }

    @Test
    fun toggleFavorite_updatesMovieFavoriteState() = runTest {
        val repository = FakeMovieRepository(
            popular = Result.success(listOf(movie(1, isFavorite = false))),
            topRated = Result.success(emptyList()),
            nowPlaying = Result.success(emptyList())
        )
        val viewModel = viewModel(repository)

        viewModel.toggleFavorite(movie(1, isFavorite = false))

        val movie = (viewModel.uiState.value.popular as MovieSectionUiState.Content).movies.first()
        assertTrue(movie.isFavorite)
    }

    private fun viewModel(repository: FakeMovieRepository): HomeViewModel {
        return HomeViewModel(
            getPopularMovies = GetPopularMoviesUseCase(repository),
            getTopRatedMovies = GetTopRatedMoviesUseCase(repository),
            getNowPlayingMovies = GetNowPlayingMoviesUseCase(repository),
            observeFavoriteIds = ObserveFavoriteIdsUseCase(repository),
            toggleFavoriteMovie = ToggleFavoriteMovieUseCase(repository)
        )
    }
}

private class FakeMovieRepository(
    private val popular: Result<List<Movie>>,
    private val topRated: Result<List<Movie>>,
    private val nowPlaying: Result<List<Movie>>
) : MovieRepository {
    private val favoriteIds = MutableStateFlow(emptySet<Int>())

    override suspend fun getPopularMovies(): List<Movie> = popular.getOrThrow()

    override suspend fun getTopRatedMovies(): List<Movie> = topRated.getOrThrow()

    override suspend fun getNowPlayingMovies(): List<Movie> = nowPlaying.getOrThrow()

    override suspend fun getMovieDetail(movieId: Int): Movie = movie(movieId)

    override suspend fun getMovieReviews(movieId: Int): List<MovieReview> = emptyList()

    override fun observeFavoriteIds(): Flow<Set<Int>> = favoriteIds

    override fun observeFavoriteMovie(movieId: Int): Flow<Movie?> {
        return favoriteIds.map { ids -> if (movieId in ids) movie(movieId, isFavorite = true) else null }
    }

    override fun observeFavoriteMovies(): Flow<List<Movie>> {
        return favoriteIds.map { ids -> ids.map { movie(it, isFavorite = true) } }
    }

    override suspend fun toggleFavorite(movie: Movie): Movie {
        val updatedIds = if (movie.id in favoriteIds.value) {
            favoriteIds.value - movie.id
        } else {
            favoriteIds.value + movie.id
        }
        favoriteIds.value = updatedIds
        return movie.copy(isFavorite = movie.id in updatedIds)
    }

    override suspend fun removeFavorite(movieId: Int) {
        favoriteIds.value = favoriteIds.value - movieId
    }
}

private fun movie(id: Int, isFavorite: Boolean = false): Movie {
    return Movie(
        id = id,
        title = "Movie $id",
        overview = "Overview $id",
        posterPath = null,
        backdropPath = null,
        releaseDate = "2026-07-05",
        voteAverage = 8.0,
        voteCount = 10,
        isFavorite = isFavorite
    )
}
