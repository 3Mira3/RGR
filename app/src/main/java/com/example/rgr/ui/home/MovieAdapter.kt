package com.example.rgr.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.rgr.R
import com.example.rgr.databinding.ItemMovieBinding
import com.example.rgr.ui.model.Movie

class MovieAdapter(
    private val onItemClick: (Movie) -> Unit,
    private val onFavoriteClick: (Movie) -> Unit
) : ListAdapter<Movie, MovieAdapter.MovieViewHolder>(MovieDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val binding = ItemMovieBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MovieViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MovieViewHolder(
        private val binding: ItemMovieBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(movie: Movie) {
            binding.apply {
                titleText.text = movie.title
                overviewText.text = movie.overview
                ratingText.text = String.format("%.1f", movie.voteAverage)

                // Завантаження постеру
                val posterUrl = if (movie.posterPath != null) {
                    "https://image.tmdb.org/t/p/w500${movie.posterPath}"
                } else {
                    null
                }

                Glide.with(root.context)
                    .load(posterUrl)
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .fallback(R.drawable.ic_launcher_background)
                    .skipMemoryCache(false)
                    .diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.ALL)
                    .into(posterImage)

                // Обробка сердечка
                favoriteButton.setImageResource(
                    if (movie.isFavorite) R.drawable.ic_heart_filled
                    else R.drawable.ic_heart_empty
                )

                favoriteButton.setOnClickListener {
                    onFavoriteClick(movie)
                }

                root.setOnClickListener {
                    onItemClick(movie)
                }
            }
        }
    }

    class MovieDiffCallback : DiffUtil.ItemCallback<Movie>() {
        override fun areItemsTheSame(oldItem: Movie, newItem: Movie): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Movie, newItem: Movie): Boolean {
            return oldItem == newItem
        }
    }
}

