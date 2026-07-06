package com.dimasarya.movie.data.local

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FavoriteMovieDaoTest {

    private lateinit var database: MovieDatabase
    private lateinit var dao: FavoriteMovieDao

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, MovieDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.favoriteMovieDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun upsertFavorite_replacesExistingFavoriteWithoutDuplicateRows() = runTest {
        dao.upsertFavorite(entity(id = 1, title = "Old title", savedAt = 1))
        dao.upsertFavorite(entity(id = 1, title = "New title", savedAt = 2))

        val favorites = dao.observeFavorites().first()

        assertEquals(1, favorites.size)
        assertEquals("New title", favorites.single().title)
    }

    @Test
    fun deleteFavoriteById_removesMatchingFavorite() = runTest {
        dao.upsertFavorite(entity(id = 1))
        dao.upsertFavorite(entity(id = 2))

        dao.deleteFavoriteById(1)

        assertNull(dao.observeFavoriteById(1).first())
        assertEquals(listOf(2), dao.observeFavoriteIds().first())
    }

    @Test
    fun observeFavorites_returnsNewestSavedFirst() = runTest {
        dao.upsertFavorite(entity(id = 1, savedAt = 10))
        dao.upsertFavorite(entity(id = 2, savedAt = 30))
        dao.upsertFavorite(entity(id = 3, savedAt = 20))

        val ids = dao.observeFavorites().first().map { it.id }

        assertEquals(listOf(2, 3, 1), ids)
    }

    @Test
    fun observeFavoriteIds_returnsSavedFavoriteIds() = runTest {
        dao.upsertFavorite(entity(id = 1))
        dao.upsertFavorite(entity(id = 2))

        assertEquals(listOf(1, 2), dao.observeFavoriteIds().first())
    }

    @Test
    fun isFavorite_reflectsSavedFavoriteState() = runTest {
        dao.upsertFavorite(entity(id = 1))

        assertTrue(dao.isFavorite(1).first())
        assertFalse(dao.isFavorite(2).first())
    }

    private fun entity(
        id: Int,
        title: String = "Movie $id",
        savedAt: Long = id.toLong()
    ): FavoriteMovieEntity {
        return FavoriteMovieEntity(
            id = id,
            title = title,
            overview = "Overview $id",
            posterPath = null,
            backdropPath = null,
            releaseDate = "2026-07-05",
            voteAverage = 8.0,
            voteCount = 10,
            savedAt = savedAt
        )
    }
}
