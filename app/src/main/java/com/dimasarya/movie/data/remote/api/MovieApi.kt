package com.dimasarya.movie.data.remote.api

import com.dimasarya.movie.data.remote.dto.MovieListResponseDto
import com.dimasarya.movie.data.remote.dto.MovieReviewListResponseDto
import retrofit2.http.GET
import retrofit2.http.Path

interface MovieApi {
    @GET("movie/popular")
    suspend fun getPopularMovies(): MovieListResponseDto

    @GET("movie/top_rated")
    suspend fun getTopRatedMovies(): MovieListResponseDto

    @GET("movie/now_playing")
    suspend fun getNowPlayingMovies(): MovieListResponseDto

    @GET("movie/{movie_id}")
    suspend fun getMovieDetail(@Path("movie_id") movieId: Int): com.dimasarya.movie.data.remote.dto.MovieDto

    @GET("movie/{movie_id}/reviews")
    suspend fun getMovieReviews(@Path("movie_id") movieId: Int): MovieReviewListResponseDto
}
