package com.dimasarya.movie.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteMovieDao {
    @Upsert
    suspend fun upsertFavorite(movie: FavoriteMovieEntity)

    @Query("DELETE FROM favorite_movies WHERE id = :id")
    suspend fun deleteFavoriteById(id: Int)

    @Query("SELECT * FROM favorite_movies ORDER BY savedAt DESC")
    fun observeFavorites(): Flow<List<FavoriteMovieEntity>>

    @Query("SELECT id FROM favorite_movies")
    fun observeFavoriteIds(): Flow<List<Int>>

    @Query("SELECT * FROM favorite_movies WHERE id = :id")
    fun observeFavoriteById(id: Int): Flow<FavoriteMovieEntity?>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_movies WHERE id = :id)")
    fun isFavorite(id: Int): Flow<Boolean>
}
