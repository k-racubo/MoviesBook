package com.example.recieptsbook

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.recieptsbook.data.models.Genre
import com.example.recieptsbook.data.models.Movie
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditMovieScreen(
    movieToEdit: Movie? = null,
    onSave: (Movie) -> Unit,
    onCancel: () -> Unit
) {
    var title by remember { mutableStateOf(movieToEdit?.title ?: "") }
    var year by remember { mutableStateOf(movieToEdit?.year?.toString() ?: "") }
    var director by remember { mutableStateOf(movieToEdit?.director ?: "") }
    var rating by remember { mutableStateOf(movieToEdit?.rating?.toString() ?: "") }
    var description by remember { mutableStateOf(movieToEdit?.description ?: "") }
    var notes by remember { mutableStateOf(movieToEdit?.notes ?: "") }
    var selectedGenre by remember { mutableStateOf(movieToEdit?.genre ?: Genre.OTHER) }
    var isWatched by remember { mutableStateOf(movieToEdit?.isWatched ?: false) }
    var imageUri by remember { mutableStateOf(movieToEdit?.imageUri) }

    val isEditing = movieToEdit != null
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    @OptIn(ExperimentalLayoutApi::class)
    fun saveImageToPrivateStorage(uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val fileName = "movie_${System.currentTimeMillis()}.jpg"
            val file = File(context.filesDir, fileName)
            inputStream?.use { input ->
                FileOutputStream(file).use { output -> input.copyTo(output) }
            }
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace(); null
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            saveImageToPrivateStorage(it)?.let { path -> imageUri = path }
        }
    }

    BackHandler { onCancel() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Редактировать фильм" else "Новый фильм") },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    val yearInt = year.toIntOrNull() ?: 0
                    val ratingFloat = rating.toFloatOrNull() ?: -1f
                    TextButton(
                        onClick = {
                            val newMovie = Movie(
                                id = movieToEdit?.id ?: System.currentTimeMillis().toInt(),
                                title = title,
                                genre = selectedGenre,
                                year = yearInt,
                                director = director.ifBlank { "Неизвестен" },
                                rating = ratingFloat.coerceIn(0f, 10f),
                                description = description,
                                notes = notes,
                                isWatched = isWatched,
                                isFavorite = movieToEdit?.isFavorite ?: false,
                                imageUri = imageUri
                            )
                            onSave(newMovie)
                        },
                        enabled = title.isNotBlank() && yearInt > 1800 && ratingFloat in 0f..10f
                    ) { Text("Сохранить") }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Постер
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clickable { imagePickerLauncher.launch("image/*") },
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (!imageUri.isNullOrEmpty()) {
                        AsyncImage(
                            model = imageUri,
                            contentDescription = "Постер",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.AddPhotoAlternate,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Нажми, чтобы добавить постер",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Название фильма *") },
                placeholder = { Text("Например: Интерстеллар") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = year,
                onValueChange = { if (it.isEmpty() || it.all(Char::isDigit)) year = it },
                label = { Text("Год выпуска *") },
                placeholder = { Text("Например: 2014") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.CalendarToday, null) }
            )

            OutlinedTextField(
                value = director,
                onValueChange = { director = it },
                label = { Text("Режиссёр") },
                placeholder = { Text("Например: Кристофер Нолан") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Person, null) }
            )

            OutlinedTextField(
                value = rating,
                onValueChange = { new ->
                    if (new.isEmpty() || new.matches(Regex("^\\d{0,2}(\\.\\d{0,1})?$"))) {
                        rating = new
                    }
                },
                label = { Text("Рейтинг (0–10) *") },
                placeholder = { Text("Например: 8.5") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Star, null) }
            )

            Text(
                "Жанр",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Genre.entries.forEach { genre ->
                    FilterChip(
                        selected = selectedGenre == genre,
                        onClick = { selectedGenre = genre },
                        label = { Text(genreLabelUi(genre)) }
                    )
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Краткое описание *") },
                placeholder = { Text("О чём фильм?") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Мои заметки") },
                placeholder = { Text("Почему хочу посмотреть, впечатления...") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 6
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(checked = isWatched, onCheckedChange = { isWatched = it })
                Spacer(Modifier.width(8.dp))
                Text(if (isWatched) "Уже просмотрен" else "Ещё не просмотрен")
            }

            Text(
                "* - обязательные поля",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

private fun genreLabelUi(g: Genre) = when (g) {
    Genre.ACTION -> "Боевик"
    Genre.COMEDY -> "Комедия"
    Genre.DRAMA -> "Драма"
    Genre.HORROR -> "Ужасы"
    Genre.SCI_FI -> "Фантастика"
    Genre.THRILLER -> "Триллер"
    Genre.ANIMATION -> "Анимация"
    Genre.OTHER -> "Другое"
}