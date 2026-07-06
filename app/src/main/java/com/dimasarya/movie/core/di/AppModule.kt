package com.dimasarya.movie.core.di

import android.content.Context
import androidx.room.Room
import com.dimasarya.movie.BuildConfig
import com.dimasarya.movie.core.config.NetworkConfig
import com.dimasarya.movie.core.network.RetrofitClient
import com.dimasarya.movie.data.local.FavoriteMovieDao
import com.dimasarya.movie.data.local.MovieDatabase
import com.dimasarya.movie.data.remote.api.MovieApi
import com.dimasarya.movie.data.repository.MovieRepositoryImpl
import com.dimasarya.movie.domain.repository.MovieRepository
import com.dimasarya.movie.domain.usecase.GetNowPlayingMoviesUseCase
import com.dimasarya.movie.domain.usecase.GetMovieDetailUseCase
import com.dimasarya.movie.domain.usecase.GetMovieReviewsUseCase
import com.dimasarya.movie.domain.usecase.GetPopularMoviesUseCase
import com.dimasarya.movie.domain.usecase.GetTopRatedMoviesUseCase
import com.dimasarya.movie.domain.usecase.ObserveFavoriteIdsUseCase
import com.dimasarya.movie.domain.usecase.ObserveFavoriteMovieUseCase
import com.dimasarya.movie.domain.usecase.ObserveFavoriteMoviesUseCase
import com.dimasarya.movie.domain.usecase.RemoveFavoriteMovieUseCase
import com.dimasarya.movie.domain.usecase.ToggleFavoriteMovieUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideNetworkConfig(): NetworkConfig {
        return NetworkConfig(
            tmdbBaseUrl = BuildConfig.TMDB_BASE_URL,
            tmdbApiKey = BuildConfig.TMDB_API_KEY,
            tmdbBearerToken = BuildConfig.TMDB_BEARER_TOKEN
        )
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(networkConfig: NetworkConfig): OkHttpClient {
        val authInterceptor = Interceptor { chain ->
            val originalRequest = chain.request()
            val requestBuilder = originalRequest.newBuilder()

            if (networkConfig.tmdbBearerToken.isNotBlank()) {
                requestBuilder.header("Authorization", "Bearer ${networkConfig.tmdbBearerToken}")
            }

            val request = if (networkConfig.tmdbBearerToken.isBlank() && networkConfig.tmdbApiKey.isNotBlank()) {
                val url = originalRequest.url.newBuilder()
                    .addQueryParameter("api_key", networkConfig.tmdbApiKey)
                    .build()
                requestBuilder.url(url).build()
            } else {
                requestBuilder.build()
            }

            chain.proceed(request)
        }

        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.NONE
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(networkConfig: NetworkConfig, okHttpClient: OkHttpClient): Retrofit {
        val baseUrl = networkConfig.tmdbBaseUrl.ifBlank { "http://localhost/" }
        return RetrofitClient.create(baseUrl.toHttpUrl().toString(), okHttpClient)
    }

    @Provides
    @Singleton
    fun provideMovieApi(retrofit: Retrofit): MovieApi {
        return retrofit.create(MovieApi::class.java)
    }
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideMovieDatabase(@ApplicationContext context: Context): MovieDatabase {
        return Room.databaseBuilder(
            context,
            MovieDatabase::class.java,
            "movie_database"
        ).build()
    }

    @Provides
    fun provideFavoriteMovieDao(movieDatabase: MovieDatabase): FavoriteMovieDao {
        return movieDatabase.favoriteMovieDao()
    }
}

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideMovieRepository(
        movieApi: MovieApi,
        favoriteMovieDao: FavoriteMovieDao,
        networkConfig: NetworkConfig
    ): MovieRepository {
        return MovieRepositoryImpl(movieApi, favoriteMovieDao, networkConfig)
    }
}

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    fun provideGetPopularMoviesUseCase(movieRepository: MovieRepository): GetPopularMoviesUseCase {
        return GetPopularMoviesUseCase(movieRepository)
    }

    @Provides
    fun provideGetTopRatedMoviesUseCase(movieRepository: MovieRepository): GetTopRatedMoviesUseCase {
        return GetTopRatedMoviesUseCase(movieRepository)
    }

    @Provides
    fun provideGetNowPlayingMoviesUseCase(movieRepository: MovieRepository): GetNowPlayingMoviesUseCase {
        return GetNowPlayingMoviesUseCase(movieRepository)
    }

    @Provides
    fun provideGetMovieDetailUseCase(movieRepository: MovieRepository): GetMovieDetailUseCase {
        return GetMovieDetailUseCase(movieRepository)
    }

    @Provides
    fun provideGetMovieReviewsUseCase(movieRepository: MovieRepository): GetMovieReviewsUseCase {
        return GetMovieReviewsUseCase(movieRepository)
    }

    @Provides
    fun provideObserveFavoriteIdsUseCase(movieRepository: MovieRepository): ObserveFavoriteIdsUseCase {
        return ObserveFavoriteIdsUseCase(movieRepository)
    }

    @Provides
    fun provideObserveFavoriteMovieUseCase(movieRepository: MovieRepository): ObserveFavoriteMovieUseCase {
        return ObserveFavoriteMovieUseCase(movieRepository)
    }

    @Provides
    fun provideObserveFavoriteMoviesUseCase(movieRepository: MovieRepository): ObserveFavoriteMoviesUseCase {
        return ObserveFavoriteMoviesUseCase(movieRepository)
    }

    @Provides
    fun provideToggleFavoriteMovieUseCase(movieRepository: MovieRepository): ToggleFavoriteMovieUseCase {
        return ToggleFavoriteMovieUseCase(movieRepository)
    }

    @Provides
    fun provideRemoveFavoriteMovieUseCase(movieRepository: MovieRepository): RemoveFavoriteMovieUseCase {
        return RemoveFavoriteMovieUseCase(movieRepository)
    }
}
