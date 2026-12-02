package com.example.recieptsbook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recieptsbook.data.models.Movie
import com.example.recieptsbook.data.models.database.MovieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MovieViewModel(
    private val repository: MovieRepository
) : ViewModel() {

    private val _movies = MutableStateFlow<List<Movie>>(emptyList())
    val movies: StateFlow<List<Movie>> = _movies.asStateFlow()

    init {
        loadMovies()
    }

    private fun loadMovies() {
        viewModelScope.launch {
            repository.getAllMovies().collect { list ->
                _movies.value = list
            }
        }
    }

    fun addMovie(movie: Movie) {
        viewModelScope.launch { repository.insertMovie(movie) }
    }

    fun updateMovie(movie: Movie) {
        viewModelScope.launch { repository.updateMovie(movie) }
    }

    fun deleteMovie(movie: Movie) {
        viewModelScope.launch { repository.deleteMovie(movie) }
    }

    fun toggleFavorite(movie: Movie) {
        viewModelScope.launch { repository.toggleFavorite(movie) }
    }

    fun toggleWatched(movie: Movie) {
        viewModelScope.launch { repository.toggleWatched(movie) }
    }
}