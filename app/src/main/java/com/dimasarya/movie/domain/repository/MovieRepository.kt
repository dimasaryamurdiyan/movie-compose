package com.dimasarya.movie.domain.repository

import com.dimasarya.movie.domain.model.Movie
import com.dimasarya.movie.domain.model.MovieReview
import kotlinx.coroutines.flow.Flow

interface MovieRepository {
    suspend fun getPopularMovies(): List<Movie>
    suspend fun getTopRatedMovies(): List<Movie>
    suspend fun getNowPlayingMovies(): List<Movie>
    suspend fun getMovieDetail(movieId: Int): Movie
    suspend fun getMovieReviews(movieId: Int): List<MovieReview>
    fun observeFavoriteIds(): Flow<Set<Int>>
    fun observeFavoriteMovie(movieId: Int): Flow<Movie?>
    fun observeFavoriteMovies(): Flow<List<Movie>>
    suspend fun toggleFavorite(movie: Movie): Movie
    suspend fun removeFavorite(movieId: Int)
}
