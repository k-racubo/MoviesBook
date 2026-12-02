package com.example.recieptsbook.data.models

data class Movie(
    val id: Int = 0,
    val title: String,               // название фильма
    val genre: Genre,                // жанр
    val year: Int,                   // год выпуска
    val director: String,            // режиссёр
    val rating: Float,               // рейтинг 0..10
    val description: String,         // краткое описание
    val notes: String = "",          // личные заметки / впечатления
    val isWatched: Boolean = false,  // просмотрен или нет
    val isFavorite: Boolean = false, // избранное
    val imageUri: String? = null,    // постер
    val createdAt: Long = System.currentTimeMillis()
)