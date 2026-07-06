package com.dimasarya.movie.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dimasarya.movie.presentation.detail.MovieDetailScreenRoute
import com.dimasarya.movie.presentation.favorite.FavoriteScreenRoute
import com.dimasarya.movie.presentation.home.HomeScreenRoute
import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
data class MovieDetailRoute(val movieId: Int)

@Serializable
object FavoriteRoute

@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = HomeRoute
    ) {
        composable<HomeRoute> {
            HomeScreenRoute(
                onMovieClick = { movieId -> navController.navigate(MovieDetailRoute(movieId)) },
                onFavoriteClick = { navController.navigate(FavoriteRoute) }
            )
        }
        composable<MovieDetailRoute> {
            MovieDetailScreenRoute(onBackClick = { navController.popBackStack() })
        }
        composable<FavoriteRoute> {
            FavoriteScreenRoute(
                onBackClick = { navController.popBackStack() },
                onMovieClick = { movieId -> navController.navigate(MovieDetailRoute(movieId)) }
            )
        }
    }
}
