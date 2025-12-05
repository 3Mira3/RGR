package com.example.rgr.data.repository

import com.example.rgr.data.local.dao.MovieDao
import com.example.rgr.data.local.dao.WishlistDao
import com.example.rgr.data.local.model.MovieEntity
import com.example.rgr.data.remote.api.TmdbApi
import com.example.rgr.data.remote.model.MovieDto
import com.example.rgr.ui.model.Movie
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

interface MoviesRepository {
    fun getNowPlayingMovies(): Flow<List<Movie>>
    fun getUpcomingMovies(): Flow<List<Movie>>
    suspend fun getMovieById(movieId: Int): Movie?
    suspend fun refreshNowPlayingMovies()
    suspend fun refreshUpcomingMovies()
    suspend fun toggleWishlist(movieId: Int)
    fun getWishlistMovies(): Flow<List<Movie>>
    suspend fun isInWishlist(movieId: Int): Boolean
}

