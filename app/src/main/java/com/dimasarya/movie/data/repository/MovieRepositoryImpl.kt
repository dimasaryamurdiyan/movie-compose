package com.dimasarya.movie.data.repository

import com.dimasarya.movie.core.config.NetworkConfig
import com.dimasarya.movie.data.local.FavoriteMovieDao
import com.dimasarya.movie.data.local.toDomain
import com.dimasarya.movie.data.local.toFavoriteEntity
import com.dimasarya.movie.data.remote.api.MovieApi
import com.dimasarya.movie.data.remote.dto.MovieListResponseDto
import com.dimasarya.movie.data.remote.dto.toDomain
import com.dimasarya.movie.domain.model.Movie
import com.dimasarya.movie.domain.model.MovieReview
import com.dimasarya.movie.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class MovieRepositoryImpl @Inject constructor(
    private val movieApi: MovieApi,
    private val favoriteMovieDao: FavoriteMovieDao,
    private val networkConfig: NetworkConfig
) : MovieRepository {

    override suspend fun getPopularMovies(): List<Movie> {
        return fetchMovies { movieApi.getPopularMovies() }
    }

    override suspend fun getTopRatedMovies(): List<Movie> {
        return fetchMovies { movieApi.getTopRatedMovies() }
    }

    override suspend fun getNowPlayingMovies(): List<Movie> {
        return fetchMovies { movieApi.getNowPlayingMovies() }
    }

    override suspend fun getMovieDetail(movieId: Int): Movie {
        ensureConfigured()
        val isFavorite = favoriteMovieDao.isFavorite(movieId).first()
        return movieApi.getMovieDetail(movieId).toDomain(isFavorite)
    }

    override suspend fun getMovieReviews(movieId: Int): List<MovieReview> {
        ensureConfigured()
        return movieApi.getMovieReviews(movieId).results.map { it.toDomain() }
    }

    override fun observeFavoriteIds(): Flow<Set<Int>> {
        return favoriteMovieDao.observeFavoriteIds().map { it.toSet() }
    }

    override fun observeFavoriteMovie(movieId: Int): Flow<Movie?> {
        return favoriteMovieDao.observeFavoriteById(movieId).map { it?.toDomain() }
    }

    override fun observeFavoriteMovies(): Flow<List<Movie>> {
        return favoriteMovieDao.observeFavorites().map { favorites -> favorites.map { it.toDomain() } }
    }

    override suspend fun toggleFavorite(movie: Movie): Movie {
        val isFavorite = favoriteMovieDao.isFavorite(movie.id).first()
        return if (isFavorite) {
            favoriteMovieDao.deleteFavoriteById(movie.id)
            movie.copy(isFavorite = false)
        } else {
            favoriteMovieDao.upsertFavorite(movie.copy(isFavorite = true).toFavoriteEntity(System.currentTimeMillis()))
            movie.copy(isFavorite = true)
        }
    }

    override suspend fun removeFavorite(movieId: Int) {
        favoriteMovieDao.deleteFavoriteById(movieId)
    }

    private suspend fun fetchMovies(block: suspend () -> MovieListResponseDto): List<Movie> {
        ensureConfigured()
        val favoriteIds = observeFavoriteIds().first()
        return block().results.map { it.toDomain(isFavorite = it.id in favoriteIds) }
    }

    private fun ensureConfigured() {
        if (!networkConfig.isConfigured) {
            error("TMDB configuration is missing. Add TMDB_BASE_URL and TMDB_API_KEY or TMDB_BEARER_TOKEN to local.properties.")
        }
    }
}
