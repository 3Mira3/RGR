package com.example.rgr.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.rgr.data.local.dao.MovieDao
import com.example.rgr.data.local.dao.WishlistDao
import com.example.rgr.data.local.model.MovieEntity
import com.example.rgr.data.local.model.WishlistEntity

@Database(
    entities = [MovieEntity::class, WishlistEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MovieDatabase : RoomDatabase() {
    abstract fun movieDao(): MovieDao
    abstract fun wishlistDao(): WishlistDao

    companion object {
        @Volatile
        private var INSTANCE: MovieDatabase? = null

        fun getDatabase(context: Context): MovieDatabase {
            return INSTANCE ?: synchronized(this) {
                try {
                    val instance = Room.databaseBuilder(
                        context.applicationContext,
                        MovieDatabase::class.java,
                        "movie_database"
                    )
                        .fallbackToDestructiveMigration() // Дозволяє пересоздавати БД при зміні версії
                        .build()
                    INSTANCE = instance
                    instance
                } catch (e: Exception) {
                    android.util.Log.e("MovieDatabase", "Error creating database", e)
                    throw e
                }
            }
        }
    }
}

