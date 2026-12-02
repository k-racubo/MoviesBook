package com.example.recieptsbook.data.models.database

import com.example.recieptsbook.data.models.Movie
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MovieRepository(private val movieDao: MovieDao) {

    fun getAllMovies(): Flow<List<Movie>> =
        movieDao.getAllMovies().map { list -> list.map { it.toMovie() } }

    fun getWatchlist(): Flow<List<Movie>> =
        movieDao.getWatchlist().map { list -> list.map { it.toMovie() } }

    suspend fun insertMovie(movie: Movie): Long =
        movieDao.insertMovie(movie.toEntity())

    suspend fun updateMovie(movie: Movie) =
        movieDao.updateMovie(movie.toEntity())

    suspend fun deleteMovie(movie: Movie) =
        movieDao.deleteMovieById(movie.id)

    suspend fun toggleFavorite(movie: Movie) {
        val updated = movie.copy(isFavorite = !movie.isFavorite)
        movieDao.updateMovie(updated.toEntity())
    }

    suspend fun toggleWatched(movie: Movie) {
        val updated = movie.copy(isWatched = !movie.isWatched)
        movieDao.updateMovie(updated.toEntity())
    }
}