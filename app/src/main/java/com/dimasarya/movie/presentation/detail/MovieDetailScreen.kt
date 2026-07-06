package com.dimasarya.movie.presentation.detail

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.dimasarya.movie.domain.model.Movie
import com.dimasarya.movie.domain.model.MovieReview
import java.util.Locale

private const val IMAGE_BASE_URL = "https://image.tmdb.org/t/p/w342"
private const val BACKDROP_IMAGE_BASE_URL = "https://image.tmdb.org/t/p/w780"

@Composable
fun MovieDetailScreenRoute(
    onBackClick: () -> Unit,
    viewModel: MovieDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    MovieDetailScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onToggleFavorite = viewModel::toggleFavorite,
        onShareClick = {
            val movie = uiState.movie ?: return@MovieDetailScreen
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "Check out ${movie.title}")
            }
            context.startActivity(Intent.createChooser(sendIntent, "Share ${movie.title}"))
        },
        onRetryDetail = viewModel::loadDetail,
        onRetryReviews = viewModel::loadReviews
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieDetailScreen(
    uiState: MovieDetailUiState,
    onBackClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShareClick: () -> Unit,
    onRetryDetail: () -> Unit,
    onRetryReviews: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showShareSheet by remember { mutableStateOf(false) }
    val movie = uiState.movie

    LaunchedEffect(uiState.favoriteError) {
        uiState.favoriteError?.let { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = movie?.title?.ifBlank { "Movie Detail" } ?: "Movie Detail",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onToggleFavorite,
                        enabled = movie != null
                    ) {
                        Icon(
                            imageVector = if (movie?.isFavorite == true) {
                                Icons.Filled.Favorite
                            } else {
                                Icons.Filled.FavoriteBorder
                            },
                            contentDescription = if (movie?.isFavorite == true) {
                                "Remove favorite"
                            } else {
                                "Add favorite"
                            }
                        )
                    }
                    IconButton(
                        onClick = { showShareSheet = true },
                        enabled = movie != null
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Share movie"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                uiState.detailError != null -> FullErrorContent(
                    message = uiState.detailError,
                    onRetry = onRetryDetail,
                    modifier = Modifier.align(Alignment.Center)
                )
                movie != null -> MovieDetailContent(
                    movie = movie,
                    reviews = uiState.reviews,
                    onRetryReviews = onRetryReviews
                )
            }
        }
    }

    if (showShareSheet && movie != null) {
        ModalBottomSheet(onDismissRequest = { showShareSheet = false }) {
            ShareSheetContent(
                movie = movie,
                onShareClick = {
                    onShareClick()
                    showShareSheet = false
                }
            )
        }
    }
}

@Composable
private fun MovieDetailContent(
    movie: Movie,
    reviews: ReviewSectionUiState,
    onRetryReviews: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("detail_content")
            .verticalScroll(rememberScrollState())
    ) {
        Backdrop(
            backdropPath = movie.backdropPath,
            title = movie.title,
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        )
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Poster(
                posterPath = movie.posterPath,
                title = movie.title,
                modifier = Modifier
                    .size(width = 88.dp, height = 132.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = movie.title.ifBlank { "Untitled" },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(text = movie.releaseDate.ifBlank { "Unknown release" })
                Text(text = String.format(Locale.US, "%.1f rating", movie.voteAverage))
                Text(text = "${movie.voteCount} votes")
            }
        }
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Overview",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(text = movie.overview.ifBlank { "No overview available" })
        }
        Text(
            text = "Reviews",
            modifier = Modifier.padding(start = 16.dp, top = 24.dp, end = 16.dp, bottom = 8.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        when (reviews) {
            ReviewSectionUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
            }
            ReviewSectionUiState.Empty -> {
                Text(
                    text = "No reviews yet",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            is ReviewSectionUiState.Error -> {
                InlineErrorContent(
                    message = reviews.message,
                    onRetry = onRetryReviews,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            is ReviewSectionUiState.Content -> {
                reviews.reviews.forEach { review ->
                    ReviewItem(review = review)
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun ReviewItem(review: MovieReview) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = review.author.ifBlank { "Anonymous" },
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            review.rating?.let {
                Text(
                    text = String.format(Locale.US, "%.1f", it),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        Text(
            text = review.createdAt.ifBlank { "Unknown date" },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = review.content,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ShareSheetContent(
    movie: Movie,
    onShareClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Share ${movie.title.ifBlank { "this movie" }}",
            style = MaterialTheme.typography.titleLarge
        )
        Text(text = "Check out ${movie.title.ifBlank { "this movie" }}")
        Button(
            onClick = onShareClick,
            modifier = Modifier.testTag("detail_share_intent_action")
        ) {
            Text("Share with Android")
        }
    }
}

@Composable
private fun Backdrop(
    backdropPath: String?,
    title: String,
    modifier: Modifier = Modifier
) {
    MovieImage(
        imagePath = backdropPath,
        baseUrl = BACKDROP_IMAGE_BASE_URL,
        contentDescription = "$title backdrop",
        fallbackText = "No Backdrop",
        modifier = modifier
    )
}

@Composable
private fun Poster(
    posterPath: String?,
    title: String,
    modifier: Modifier = Modifier
) {
    MovieImage(
        imagePath = posterPath,
        baseUrl = IMAGE_BASE_URL,
        contentDescription = "$title poster",
        fallbackText = "No Poster",
        modifier = modifier.aspectRatio(2f / 3f)
    )
}

@Composable
private fun MovieImage(
    imagePath: String?,
    baseUrl: String,
    contentDescription: String,
    fallbackText: String,
    modifier: Modifier = Modifier
) {
    if (imagePath.isNullOrBlank()) {
        Box(
            modifier = modifier
                .clip(MaterialTheme.shapes.small)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = fallbackText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        AsyncImage(
            model = baseUrl + imagePath,
            contentDescription = contentDescription,
            modifier = modifier.clip(MaterialTheme.shapes.small),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
private fun FullErrorContent(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error
        )
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}

@Composable
private fun InlineErrorContent(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = message,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.size(8.dp))
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}
