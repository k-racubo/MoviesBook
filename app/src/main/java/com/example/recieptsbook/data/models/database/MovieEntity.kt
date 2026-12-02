package com.example.recieptsbook.data.models.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.recieptsbook.data.models.Genre
import com.example.recieptsbook.data.models.Movie

@Entity(tableName = "movies")
data class MovieEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val genre: String,
    val year: Int,
    val director: String,
    val rating: Float,
    val description: String,
    val notes: String,
    val isWatched: Boolean = false,
    val isFavorite: Boolean = false,
    val imageUri: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

fun MovieEntity.toMovie(): Movie = Movie(
    id = id,
    title = title,
    genre = Genre.fromString(genre),
    year = year,
    director = director,
    rating = rating,
    description = description,
    notes = notes,
    isWatched = isWatched,
    isFavorite = isFavorite,
    imageUri = imageUri,
    createdAt = createdAt
)

fun Movie.toEntity(): MovieEntity = MovieEntity(
    id = id,
    title = title,
    genre = genre.name,
    year = year,
    director = director,
    rating = rating,
    description = description,
    notes = notes,
    isWatched = isWatched,
    isFavorite = isFavorite,
    imageUri = imageUri,
    createdAt = createdAt
)