package com.example.rgr.data.repository

import android.util.Log
import com.example.rgr.data.local.dao.MovieDao
import com.example.rgr.data.local.dao.WishlistDao
import com.example.rgr.data.local.model.MovieEntity
import com.example.rgr.data.remote.api.TmdbApi
import com.example.rgr.ui.model.Movie
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class MoviesRepositoryImpl(
    private val tmdbApi: TmdbApi,
    private val movieDao: MovieDao,
    private val wishlistDao: WishlistDao,
    private val apiKey: String
) : MoviesRepository {

    override fun getNowPlayingMovies(): Flow<List<Movie>> {
        return combine(
            movieDao.getNowPlayingMovies(),
            wishlistDao.getAllWishlistItems()
        ) { movies, wishlist ->
            Log.d("MoviesRepository", "getNowPlayingMovies: ${movies.size} movies from DB, ${wishlist.size} in wishlist")
            val wishlistIds = wishlist.map { it.movieId }.toSet()
            movies.map { entity ->
                entity.toMovie(wishlistIds.contains(entity.id))
            }
        }
    }

    override fun getUpcomingMovies(): Flow<List<Movie>> {
        return combine(
            movieDao.getUpcomingMovies(),
            wishlistDao.getAllWishlistItems()
        ) { movies, wishlist ->
            val wishlistIds = wishlist.map { it.movieId }.toSet()
            movies.map { entity ->
                entity.toMovie(wishlistIds.contains(entity.id))
            }
        }
    }

    override suspend fun getMovieById(movieId: Int): Movie? {
        val entity = movieDao.getMovieById(movieId) ?: return null
        val isFavorite = wishlistDao.isInWishlist(movieId)
        return entity.toMovie(isFavorite)
    }

    override suspend fun refreshNowPlayingMovies() {
        try {
            Log.d("MoviesRepository", "Fetching now playing movies from API...")
            val response = tmdbApi.getNowPlayingMovies(apiKey)
            Log.d("MoviesRepository", "Received ${response.results.size} movies from API")
            val movies = response.results.map { dto ->
                dto.toEntity().copy(isNowPlaying = true)
            }
            movieDao.clearNowPlaying()
            movieDao.insertMovies(movies)
            Log.d("MoviesRepository", "Saved ${movies.size} movies to database")
        } catch (e: Exception) {
            Log.e("MoviesRepository", "Error refreshing now playing movies", e)
            Log.e("MoviesRepository", "Error message: ${e.message}")
            // Не очищаємо дані при помилці, щоб показати кешовані дані
            if (e.message?.contains("Unable to resolve host") == true || 
                e.message?.contains("No address associated") == true) {
                Log.w("MoviesRepository", "Network error - using cached data")
            }
            throw e
        }
    }

    override suspend fun refreshUpcomingMovies() {
        try {
            val response = tmdbApi.getUpcomingMovies(apiKey)
            val movies = response.results.map { dto ->
                dto.toEntity().copy(isUpcoming = true)
            }
            movieDao.clearUpcoming()
            movieDao.insertMovies(movies)
        } catch (e: Exception) {
            Log.e("MoviesRepository", "Error refreshing upcoming movies", e)
            // Не очищаємо дані при помилці, щоб показати кешовані дані
            if (e.message?.contains("Unable to resolve host") == true || 
                e.message?.contains("No address associated") == true) {
                Log.w("MoviesRepository", "Network error - using cached data")
            }
            throw e
        }
    }

    override suspend fun toggleWishlist(movieId: Int) {
        val existing = wishlistDao.getWishlistItem(movieId)
        if (existing != null) {
            wishlistDao.deleteWishlistItem(existing)
        } else {
            wishlistDao.insertWishlistItem(
                com.example.rgr.data.local.model.WishlistEntity(movieId = movieId)
            )
        }
    }

    override fun getWishlistMovies(): Flow<List<Movie>> {
        return combine(
            wishlistDao.getAllWishlistItems(),
            movieDao.getNowPlayingMovies(),
            movieDao.getUpcomingMovies()
        ) { wishlist, nowPlaying, upcoming ->
            val allMovies = (nowPlaying + upcoming).associateBy { it.id }
            wishlist.mapNotNull { wishlistItem ->
                allMovies[wishlistItem.movieId]?.toMovie(isFavorite = true)
            }
        }
    }

    override suspend fun isInWishlist(movieId: Int): Boolean {
        return wishlistDao.isInWishlist(movieId)
    }

    private fun MovieEntity.toMovie(isFavorite: Boolean): Movie {
        return Movie(
            id = id,
            title = title,
            overview = overview,
            posterPath = posterPath,
            backdropPath = backdropPath,
            releaseDate = releaseDate,
            voteAverage = voteAverage,
            voteCount = voteCount,
            popularity = popularity,
            isFavorite = isFavorite
        )
    }
}

