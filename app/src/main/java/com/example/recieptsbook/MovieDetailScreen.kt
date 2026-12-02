package com.example.recieptsbook

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.recieptsbook.data.models.Genre
import com.example.recieptsbook.data.models.Movie
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieDetailScreen(
    movie: Movie,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onWatchedToggle: () -> Unit
) {
    BackHandler { onBackClick() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(movie.title, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = onFavoriteClick) {
                        Icon(
                            painter = painterResource(
                                if (movie.isFavorite) R.drawable.ic_star_filled
                                else R.drawable.ic_star_outline
                            ),
                            contentDescription = "Избранное",
                            tint = if (movie.isFavorite) Color(0xFFFFD700) else Color.White
                        )
                    }
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Default.Edit, contentDescription = "Редактировать", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onDeleteClick,
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Delete, contentDescription = "Удалить")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Постер
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                ) {
                    if (!movie.imageUri.isNullOrEmpty()) {
                        AsyncImage(
                            model = File(movie.imageUri),
                            contentDescription = movie.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFFF5F5F5), Color(0xFFE0E0E0))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Movie,
                                    contentDescription = "Нет постера",
                                    modifier = Modifier.size(64.dp),
                                    tint = Color.Gray
                                )
                                Spacer(Modifier.height(8.dp))
                                Text("Нет постера", fontSize = 14.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }

            // Основная информация
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(movie.title, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = Color(0xFFFFB300)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("${movie.rating}/10", fontSize = 16.sp)
                            }

                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = genreColor(movie.genre).copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = genreLabel(movie.genre),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = genreColor(movie.genre)
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Text("🎬 ${movie.year} год  •  🎥 ${movie.director}", fontSize = 15.sp)

                        Spacer(Modifier.height(12.dp))

                        Button(
                            onClick = onWatchedToggle,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (movie.isWatched) Color(0xFF2E7D32)
                                else MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(
                                if (movie.isWatched) Icons.Default.CheckCircle else Icons.Default.PlayArrow,
                                contentDescription = null
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(if (movie.isWatched) "Просмотрен" else "Отметить просмотренным")
                        }
                    }
                }
            }

            // Описание
            item {
                InfoCard("📝 Описание", movie.description.ifEmpty { "Описание не указано" })
            }

            // Заметки
            item {
                InfoCard("🗒️ Мои заметки", movie.notes.ifEmpty { "Заметок пока нет" })
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, content: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(content, fontSize = 16.sp, lineHeight = 24.sp)
        }
    }
}

fun genreLabel(g: Genre) = when (g) {
    Genre.ACTION -> "Боевик"
    Genre.COMEDY -> "Комедия"
    Genre.DRAMA -> "Драма"
    Genre.HORROR -> "Ужасы"
    Genre.SCI_FI -> "Фантастика"
    Genre.THRILLER -> "Триллер"
    Genre.ANIMATION -> "Анимация"
    Genre.OTHER -> "Другое"
}

private fun genreColor(g: Genre) = when (g) {
    Genre.ACTION -> Color(0xFFD32F2F)
    Genre.COMEDY -> Color(0xFFFBC02D)
    Genre.DRAMA -> Color(0xFF7B1FA2)
    Genre.HORROR -> Color(0xFF212121)
    Genre.SCI_FI -> Color(0xFF1976D2)
    Genre.THRILLER -> Color(0xFF00695C)
    Genre.ANIMATION -> Color(0xFFEF6C00)
    Genre.OTHER -> Color(0xFF616161)
}