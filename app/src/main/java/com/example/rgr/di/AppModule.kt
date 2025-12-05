package com.example.rgr.di

import android.content.Context
import com.example.rgr.data.local.database.MovieDatabase
import com.example.rgr.data.remote.api.TmdbApi
import com.example.rgr.data.repository.MoviesRepository
import com.example.rgr.data.repository.MoviesRepositoryImpl
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object AppModule {
    private const val BASE_URL = "https://api.themoviedb.org/3/"
    private const val API_KEY = "d1b6214a126b80928dd52b74021f86c9"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val tmdbApi: TmdbApi = retrofit.create(TmdbApi::class.java)

    fun provideDatabase(context: Context): MovieDatabase {
        return MovieDatabase.getDatabase(context)
    }

    fun provideMoviesRepository(
        context: Context,
        apiKey: String = API_KEY
    ): MoviesRepository {
        return try {
            val database = provideDatabase(context)
            MoviesRepositoryImpl(
                tmdbApi = tmdbApi,
                movieDao = database.movieDao(),
                wishlistDao = database.wishlistDao(),
                apiKey = apiKey
            )
        } catch (e: Exception) {
            android.util.Log.e("AppModule", "Error providing repository", e)
            throw e
        }
    }
}

