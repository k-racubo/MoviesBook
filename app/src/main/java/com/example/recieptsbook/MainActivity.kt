package com.example.recieptsbook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.recieptsbook.data.models.Movie
import com.example.recieptsbook.data.models.database.MovieDatabase
import com.example.recieptsbook.data.models.database.MovieRepository
import com.example.recieptsbook.ui.theme.RecieptsBookTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: MovieViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        window.setBackgroundDrawable(null)
        super.onCreate(savedInstanceState)

        val database = MovieDatabase.getDatabase(this)
        val repository = MovieRepository(database.movieDao())
        viewModel = MovieViewModel(repository)

        setContent {
            RecieptsBookTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppWithSplashScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun AppWithSplashScreen(viewModel: MovieViewModel) {
    var isSplashFinished by remember { mutableStateOf(false) }
    var currentMovie by remember { mutableStateOf<Movie?>(null) }
    var isAddingMovie by remember { mutableStateOf(false) }
    var editingMovie by remember { mutableStateOf<Movie?>(null) }

    val movies by viewModel.movies.collectAsState()

    LaunchedEffect(Unit) {
        delay(1500)
        isSplashFinished = true
    }

    if (!isSplashFinished) {
        SplashScreen()
    } else if (editingMovie != null) {
        AddEditMovieScreen(
            movieToEdit = editingMovie,
            onSave = { updated ->
                viewModel.updateMovie(updated)
                currentMovie = updated
                editingMovie = null
            },
            onCancel = { editingMovie = null }
        )
    } else if (isAddingMovie) {
        AddEditMovieScreen(
            movieToEdit = null,
            onSave = { newMovie ->
                viewModel.addMovie(newMovie)
                isAddingMovie = false
            },
            onCancel = { isAddingMovie = false }
        )
    } else if (currentMovie != null) {
        MovieDetailScreen(
            movie = currentMovie!!,
            onBackClick = { currentMovie = null },
            onEditClick = {
                editingMovie = currentMovie
                currentMovie = null
            },
            onDeleteClick = {
                viewModel.deleteMovie(currentMovie!!)
                currentMovie = null
            },
            onFavoriteClick = {
                viewModel.toggleFavorite(currentMovie!!)
                currentMovie = currentMovie!!.copy(isFavorite = !currentMovie!!.isFavorite)
            },
            onWatchedToggle = {
                viewModel.toggleWatched(currentMovie!!)
                currentMovie = currentMovie!!.copy(isWatched = !currentMovie!!.isWatched)
            }
        )
    } else {
        MainScreen(
            movies = movies,
            onMovieClick = { currentMovie = it },
            onAddClick = { isAddingMovie = true },
            onFavoriteClick = { viewModel.toggleFavorite(it) },
            onWatchedToggle = { viewModel.toggleWatched(it) }
        )
    }
}

@Composable
fun SplashScreen() {
    val infiniteTransition = rememberInfiniteTransition()
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.primaryContainer
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .scale(scale)
                    .background(
                        color = Color.White.copy(alpha = 0.2f),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(60.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🎬", fontSize = 60.sp)
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Хочу посмотреть",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Список фильмов на вечер",
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}