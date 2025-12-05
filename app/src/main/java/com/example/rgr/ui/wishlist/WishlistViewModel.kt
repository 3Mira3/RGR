package com.example.rgr.ui.wishlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rgr.data.repository.MoviesRepository
import com.example.rgr.ui.model.Movie
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WishlistViewModel(
    private val repository: MoviesRepository
) : ViewModel() {

    private val _movies = MutableStateFlow<List<Movie>>(emptyList())
    val movies: StateFlow<List<Movie>> = _movies.asStateFlow()

    init {
        // Не викликаємо loadWishlist() тут, щоб уникнути проблем з ініціалізацією
    }

    fun loadWishlist() {
        viewModelScope.launch {
            repository.getWishlistMovies().collect { movieList ->
                _movies.value = movieList
            }
        }
    }

    fun removeFromWishlist(movieId: Int) {
        viewModelScope.launch {
            repository.toggleWishlist(movieId)
        }
    }
}

