package com.dimasarya.movie.presentation.favorite

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.dimasarya.movie.domain.model.Movie
import com.dimasarya.movie.ui.theme.MovieAppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class FavoriteScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun emptyState_rendersNoFavoriteMessage() {
        setFavoriteContent(uiState = FavoriteUiState(isLoading = false))

        composeRule.onNodeWithText("No favorite movies").assertIsDisplayed()
    }

    @Test
    fun favoriteCardClick_invokesDetailNavigationCallback() {
        var clickedMovieId: Int? = null
        setFavoriteContent(onMovieClick = { clickedMovieId = it })

        composeRule.onNodeWithTag("favorite_movie_card_1").performClick()

        assertEquals(1, clickedMovieId)
    }

    @Test
    fun removeFavoriteClick_invokesRemoveCallback() {
        var removedMovieId: Int? = null
        setFavoriteContent(onRemoveFavorite = { removedMovieId = it })

        composeRule.onNodeWithContentDescription("Remove favorite").performClick()

        assertEquals(1, removedMovieId)
    }

    private fun setFavoriteContent(
        uiState: FavoriteUiState = FavoriteUiState(isLoading = false, movies = listOf(movie(1))),
        onMovieClick: (Int) -> Unit = {},
        onRemoveFavorite: (Int) -> Unit = {}
    ) {
        composeRule.setContent {
            MovieAppTheme {
                FavoriteScreen(
                    uiState = uiState,
                    onBackClick = {},
                    onMovieClick = onMovieClick,
                    onRemoveFavorite = onRemoveFavorite,
                    onRetry = {}
                )
            }
        }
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
