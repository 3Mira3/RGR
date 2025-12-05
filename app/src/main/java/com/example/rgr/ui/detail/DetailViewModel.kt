package com.example.rgr.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rgr.data.repository.MoviesRepository
import com.example.rgr.ui.model.Movie
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetailViewModel(
    private val repository: MoviesRepository
) : ViewModel() {

    private val _movie = MutableStateFlow<Movie?>(null)
    val movie: StateFlow<Movie?> = _movie.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun loadMovie(movieId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _movie.value = repository.getMovieById(movieId)
            } catch (e: Exception) {
                _error.value = e.message ?: "Помилка завантаження фільму"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleFavorite(movieId: Int) {
        viewModelScope.launch {
            try {
                repository.toggleWishlist(movieId)
                // Оновлюємо стан фільму
                val currentMovie = _movie.value
                if (currentMovie != null) {
                    val isFavorite = repository.isInWishlist(movieId)
                    _movie.value = currentMovie.copy(isFavorite = isFavorite)
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Помилка додавання до wishlist"
            }
        }
    }
}

