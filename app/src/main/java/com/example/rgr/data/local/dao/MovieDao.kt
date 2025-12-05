package com.example.rgr.data.local.dao

import androidx.room.*
import com.example.rgr.data.local.model.MovieEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {
    @Query("SELECT * FROM movies WHERE isNowPlaying = 1 ORDER BY popularity DESC")
    fun getNowPlayingMovies(): Flow<List<MovieEntity>>
    
    @Query("SELECT COUNT(*) FROM movies WHERE isNowPlaying = 1")
    suspend fun getNowPlayingCount(): Int

    @Query("SELECT * FROM movies WHERE isUpcoming = 1 ORDER BY releaseDate ASC")
    fun getUpcomingMovies(): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies WHERE id = :movieId")
    suspend fun getMovieById(movieId: Int): MovieEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovies(movies: List<MovieEntity>)

    @Query("DELETE FROM movies WHERE isNowPlaying = 1")
    suspend fun clearNowPlaying()

    @Query("DELETE FROM movies WHERE isUpcoming = 1")
    suspend fun clearUpcoming()

    @Query("UPDATE movies SET isNowPlaying = 0, isUpcoming = 0")
    suspend fun clearAllFlags()
}

