package com.dimasarya.movie.presentation.detail

import androidx.lifecycle.SavedStateHandle
import com.dimasarya.movie.domain.model.Movie
import com.dimasarya.movie.domain.model.MovieReview
import com.dimasarya.movie.domain.repository.MovieRepository
import com.dimasarya.movie.domain.usecase.GetMovieDetailUseCase
import com.dimasarya.movie.domain.usecase.GetMovieReviewsUseCase
import com.dimasarya.movie.domain.usecase.ObserveFavoriteMovieUseCase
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

class MovieDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun loadDetail_whenDetailAndReviewsSucceed_showsContent() = runTest {
        val repository = FakeMovieRepository(
            detail = Result.success(movie(1)),
            reviews = Result.success(listOf(review(1)))
        )
        val viewModel = viewModel(repository)

        val state = viewModel.uiState.value

        assertEquals(movie(1), state.movie)
        assertEquals(listOf(review(1)), (state.reviews as ReviewSectionUiState.Content).reviews)
        assertFalse(state.isLoading)
    }

    @Test
    fun loadDetail_whenDetailFails_showsFullFailure() = runTest {
        val repository = FakeMovieRepository(
            detail = Result.failure(IllegalStateException("detail failed")),
            reviews = Result.success(emptyList())
        )
        val viewModel = viewModel(repository)

        val state = viewModel.uiState.value

        assertEquals("detail failed", state.detailError)
        assertTrue(state.movie == null)
    }

    @Test
    fun loadDetail_whenReviewsFailAfterDetailSucceeds_keepsContentWithReviewError() = runTest {
        val repository = FakeMovieRepository(
            detail = Result.success(movie(1)),
            reviews = Result.failure(IllegalStateException("review failed"))
        )
        val viewModel = viewModel(repository)

        val state = viewModel.uiState.value

        assertEquals(movie(1), state.movie)
        assertEquals("review failed", (state.reviews as ReviewSectionUiState.Error).message)
    }

    @Test
    fun loadDetail_whenReviewsAreEmpty_showsEmptyReviews() = runTest {
        val repository = FakeMovieRepository(
            detail = Result.success(movie(1)),
            reviews = Result.success(emptyList())
        )
        val viewModel = viewModel(repository)

        assertTrue(viewModel.uiState.value.reviews is ReviewSectionUiState.Empty)
    }

    @Test
    fun toggleFavorite_updatesMovieFavoriteState() = runTest {
        val repository = FakeMovieRepository(
            detail = Result.success(movie(1, isFavorite = false)),
            reviews = Result.success(emptyList())
        )
        val viewModel = viewModel(repository)

        viewModel.toggleFavorite()

        assertTrue(viewModel.uiState.value.movie?.isFavorite == true)
    }

    private fun viewModel(repository: FakeMovieRepository): MovieDetailViewModel {
        return MovieDetailViewModel(
            savedStateHandle = SavedStateHandle(mapOf("movieId" to 1)),
            getMovieDetail = GetMovieDetailUseCase(repository),
            getMovieReviews = GetMovieReviewsUseCase(repository),
            observeFavoriteMovie = ObserveFavoriteMovieUseCase(repository),
            toggleFavoriteMovie = ToggleFavoriteMovieUseCase(repository)
        )
    }
}

private class FakeMovieRepository(
    private val detail: Result<Movie>,
    private val reviews: Result<List<MovieReview>>
) : MovieRepository {
    private val favoriteMovies = MutableStateFlow(emptyMap<Int, Movie>())

    override suspend fun getPopularMovies(): List<Movie> = emptyList()

    override suspend fun getTopRatedMovies(): List<Movie> = emptyList()

    override suspend fun getNowPlayingMovies(): List<Movie> = emptyList()

    override suspend fun getMovieDetail(movieId: Int): Movie = detail.getOrThrow()

    override suspend fun getMovieReviews(movieId: Int): List<MovieReview> = reviews.getOrThrow()

    override fun observeFavoriteIds(): Flow<Set<Int>> = favoriteMovies.map { it.keys }

    override fun observeFavoriteMovie(movieId: Int): Flow<Movie?> {
        return favoriteMovies.map { it[movieId] }
    }

    override fun observeFavoriteMovies(): Flow<List<Movie>> {
        return favoriteMovies.map { it.values.toList() }
    }

    override suspend fun toggleFavorite(movie: Movie): Movie {
        val updated = if (movie.id in favoriteMovies.value) {
            favoriteMovies.value - movie.id
        } else {
            favoriteMovies.value + (movie.id to movie.copy(isFavorite = true))
        }
        favoriteMovies.value = updated
        return movie.copy(isFavorite = movie.id in updated)
    }

    override suspend fun removeFavorite(movieId: Int) {
        favoriteMovies.value = favoriteMovies.value - movieId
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

private fun review(id: Int): MovieReview {
    return MovieReview(
        id = "review-$id",
        author = "Author $id",
        content = "Review content $id",
        createdAt = "2026-07-05",
        rating = 8.5
    )
}
