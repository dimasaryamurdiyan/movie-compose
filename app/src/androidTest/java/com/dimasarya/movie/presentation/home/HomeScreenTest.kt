package com.dimasarya.movie.presentation.home

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.dimasarya.movie.domain.model.Movie
import com.dimasarya.movie.ui.theme.MovieAppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeScreen_rendersThreeSectionTitles() {
        setHomeContent()

        composeRule.onNodeWithText("Popular Movie").assertExists()
        composeRule.onNodeWithText("Top Rated").assertExists()
        composeRule.onNodeWithText("Now Playing").assertExists()
    }

    @Test
    fun movieCardClick_invokesDetailNavigationCallback() {
        var clickedMovieId: Int? = null
        setHomeContent(onMovieClick = { clickedMovieId = it })

        composeRule.onNodeWithTag("movie_card_1").performClick()

        assertEquals(1, clickedMovieId)
    }

    @Test
    fun topBarFavoriteClick_invokesFavoriteNavigationCallback() {
        var clicked = false
        setHomeContent(onFavoriteClick = { clicked = true })

        composeRule.onNodeWithContentDescription("Open favorites").performClick()

        assertTrue(clicked)
    }

    private fun setHomeContent(
        onMovieClick: (Int) -> Unit = {},
        onFavoriteClick: () -> Unit = {}
    ) {
        composeRule.setContent {
            MovieAppTheme {
                HomeScreen(
                    uiState = HomeUiState(
                        popular = MovieSectionUiState.Content(listOf(movie(1))),
                        topRated = MovieSectionUiState.Content(listOf(movie(2))),
                        nowPlaying = MovieSectionUiState.Content(listOf(movie(3)))
                    ),
                    onMovieClick = onMovieClick,
                    onFavoriteClick = onFavoriteClick,
                    onToggleFavorite = {},
                    onRetryAll = {},
                    onRetryPopular = {},
                    onRetryTopRated = {},
                    onRetryNowPlaying = {}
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
        voteCount = 10
    )
}
