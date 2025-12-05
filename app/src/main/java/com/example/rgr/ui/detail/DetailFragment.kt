package com.example.rgr.ui.detail

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.rgr.R
import com.example.rgr.databinding.FragmentDetailBinding
import com.example.rgr.di.AppModule
import kotlinx.coroutines.launch

class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DetailViewModel by viewModels {
        DetailViewModelFactory(
            AppModule.provideMoviesRepository(requireContext())
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val movieId = arguments?.getInt("movieId") ?: return

        observeViewModel()
        viewModel.loadMovie(movieId)

        binding.backButton.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        binding.favoriteButton.setOnClickListener {
            viewModel.toggleFavorite(movieId)
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.movie.collect { movie ->
                movie?.let {
                    displayMovie(it)
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.isLoading.collect { isLoading ->
                binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            }
        }
    }

    private fun displayMovie(movie: com.example.rgr.ui.model.Movie) {
        binding.apply {
            titleText.text = movie.title
            overviewText.text = movie.overview
            ratingText.text = String.format("Рейтинг: %.1f", movie.voteAverage)
            releaseDateText.text = "Дата виходу: ${movie.releaseDate ?: "Невідома"}"

            val backdropUrl = if (movie.backdropPath != null) {
                "https://image.tmdb.org/t/p/w1280${movie.backdropPath}"
            } else {
                null
            }

            Glide.with(requireContext())
                .load(backdropUrl)
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .fallback(R.drawable.ic_launcher_background)
                .skipMemoryCache(false)
                .diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.ALL)
                .into(backdropImage)

            backdropImage.setOnClickListener {
                ImageFullscreenDialog.newInstance(backdropUrl).show(
                    parentFragmentManager,
                    "ImageFullscreenDialog"
                )
            }

            favoriteButton.setImageResource(
                if (movie.isFavorite) R.drawable.ic_heart_filled
                else R.drawable.ic_heart_empty
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

