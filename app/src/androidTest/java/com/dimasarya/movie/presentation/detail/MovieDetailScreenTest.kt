package com.dimasarya.movie.presentation.detail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.dimasarya.movie.domain.model.Movie
import com.dimasarya.movie.ui.theme.MovieAppTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MovieDetailScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun shareClick_opensBottomSheet() {
        setDetailContent()

        composeRule.onNodeWithContentDescription("Share movie").performClick()

        composeRule.onNodeWithText("Share Movie 1").assertIsDisplayed()
        composeRule.onNodeWithText("Share with Android").assertIsDisplayed()
    }

    @Test
    fun emptyReviews_renderNoReviewsMessage() {
        setDetailContent()

        composeRule.onNodeWithText("No reviews yet").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun backClick_invokesBackCallback() {
        var clicked = false
        setDetailContent(onBackClick = { clicked = true })

        composeRule.onNodeWithContentDescription("Back").performClick()

        assertTrue(clicked)
    }

    private fun setDetailContent(
        onBackClick: () -> Unit = {}
    ) {
        composeRule.setContent {
            MovieAppTheme {
                MovieDetailScreen(
                    uiState = MovieDetailUiState(
                        isLoading = false,
                        movie = movie(1),
                        reviews = ReviewSectionUiState.Empty
                    ),
                    onBackClick = onBackClick,
                    onToggleFavorite = {},
                    onShareClick = {},
                    onRetryDetail = {},
                    onRetryReviews = {}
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
