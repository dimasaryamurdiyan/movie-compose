package com.dimasarya.movie.data.repository

import com.dimasarya.movie.core.config.NetworkConfig
import com.dimasarya.movie.data.local.FavoriteMovieDao
import com.dimasarya.movie.data.local.FavoriteMovieEntity
import com.dimasarya.movie.data.remote.api.MovieApi
import com.dimasarya.movie.data.remote.dto.MovieDto
import com.dimasarya.movie.data.remote.dto.MovieListResponseDto
import com.dimasarya.movie.data.remote.dto.MovieReviewListResponseDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MovieRepositoryImplTest {

    @Test
    fun getPopularMovies_mapsRemoteMoviesWithLocalFavoriteState() = runTest {
        val api = FakeMovieApi(
            popular = MovieListResponseDto(
                results = listOf(
                    MovieDto(id = 1, title = "Not Favorite"),
                    MovieDto(id = 2, title = "Favorite")
                )
            )
        )
        val dao = FakeFavoriteMovieDao(favoriteIds = listOf(2))
        val repository = MovieRepositoryImpl(
            movieApi = api,
            favoriteMovieDao = dao,
            networkConfig = NetworkConfig("https://example.com/", "key", "")
        )

        val movies = repository.getPopularMovies()

        assertFalse(movies.first { it.id == 1 }.isFavorite)
        assertTrue(movies.first { it.id == 2 }.isFavorite)
    }
}

private class FakeMovieApi(
    private val popular: MovieListResponseDto = MovieListResponseDto(),
    private val topRated: MovieListResponseDto = MovieListResponseDto(),
    private val nowPlaying: MovieListResponseDto = MovieListResponseDto()
) : MovieApi {
    override suspend fun getPopularMovies(): MovieListResponseDto = popular

    override suspend fun getTopRatedMovies(): MovieListResponseDto = topRated

    override suspend fun getNowPlayingMovies(): MovieListResponseDto = nowPlaying

    override suspend fun getMovieDetail(movieId: Int): MovieDto = MovieDto(id = movieId, title = "Movie $movieId")

    override suspend fun getMovieReviews(movieId: Int): MovieReviewListResponseDto = MovieReviewListResponseDto()
}

private class FakeFavoriteMovieDao(
    favoriteIds: List<Int>
) : FavoriteMovieDao {
    private val favorites = MutableStateFlow(
        favoriteIds.map {
            FavoriteMovieEntity(
                id = it,
                title = "Movie $it",
                overview = "",
                posterPath = null,
                backdropPath = null,
                releaseDate = "",
                voteAverage = 0.0,
                voteCount = 0,
                savedAt = it.toLong()
            )
        }
    )

    override suspend fun upsertFavorite(movie: FavoriteMovieEntity) {
        favorites.value = favorites.value.filterNot { it.id == movie.id } + movie
    }

    override suspend fun deleteFavoriteById(id: Int) {
        favorites.value = favorites.value.filterNot { it.id == id }
    }

    override fun observeFavorites(): Flow<List<FavoriteMovieEntity>> = favorites

    override fun observeFavoriteIds(): Flow<List<Int>> = favorites.map { movies -> movies.map { it.id } }

    override fun observeFavoriteById(id: Int): Flow<FavoriteMovieEntity?> {
        return favorites.map { movies -> movies.firstOrNull { it.id == id } }
    }

    override fun isFavorite(id: Int): Flow<Boolean> {
        return favorites.map { movies -> movies.any { it.id == id } }
    }
}
