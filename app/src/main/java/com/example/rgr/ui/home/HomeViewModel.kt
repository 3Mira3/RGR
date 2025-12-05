package com.example.rgr.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rgr.data.repository.MoviesRepository
import com.example.rgr.ui.model.Movie
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: MoviesRepository
) : ViewModel() {

    private val _movies = MutableStateFlow<List<Movie>>(emptyList())
    val movies: StateFlow<List<Movie>> = _movies.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        // Не викликаємо loadMovies() тут, щоб уникнути проблем з ініціалізацією
    }

    fun loadMovies() {
        viewModelScope.launch {
            try {
                repository.getNowPlayingMovies().collect { movieList ->
                    _movies.value = movieList
                    android.util.Log.d("HomeViewModel", "Movies loaded: ${movieList.size}")
                    // Очищаємо помилку, якщо дані завантажилися
                    if (movieList.isNotEmpty()) {
                        _error.value = null
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("HomeViewModel", "Error loading movies", e)
                e.printStackTrace()
                // Не встановлюємо помилку тут, щоб не блокувати UI
            }
        }
    }

    fun refreshMovies() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                repository.refreshNowPlayingMovies()
                // Очищаємо помилку після успішного оновлення
                _error.value = null
            } catch (e: Exception) {
                val errorMessage = when {
                    e.message?.contains("Unable to resolve host") == true -> 
                        "Перевірте підключення до інтернету"
                    e.message?.contains("No address associated") == true -> 
                        "Перевірте підключення до інтернету"
                    else -> e.message ?: "Помилка завантаження даних"
                }
                _error.value = errorMessage
                android.util.Log.e("HomeViewModel", "Error refreshing: $errorMessage", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleFavorite(movieId: Int) {
        viewModelScope.launch {
            try {
                repository.toggleWishlist(movieId)
            } catch (e: Exception) {
                _error.value = e.message ?: "Помилка додавання до wishlist"
            }
        }
    }
}

