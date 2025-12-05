package com.example.rgr.ui.upcoming

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rgr.R
import com.example.rgr.databinding.FragmentUpcomingBinding
import com.example.rgr.di.AppModule
import com.example.rgr.ui.home.MovieAdapter
import kotlinx.coroutines.launch

class UpcomingFragment : Fragment() {

    private var _binding: FragmentUpcomingBinding? = null
    private val binding get() = _binding!!

    private val viewModel: UpcomingViewModel by viewModels {
        UpcomingViewModelFactory(
            AppModule.provideMoviesRepository(requireContext())
        )
    }

    private lateinit var adapter: MovieAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUpcomingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        try {
            setupRecyclerView()
            setupSwipeRefresh()
            observeViewModel()
            
            viewModel.loadMovies()
            viewModel.refreshMovies()
        } catch (e: Exception) {
            android.util.Log.e("UpcomingFragment", "Error in onViewCreated", e)
            e.printStackTrace()
        }
    }

    private fun setupRecyclerView() {
        adapter = MovieAdapter(
            onItemClick = { movie ->
                navigateToDetail(movie.id)
            },
            onFavoriteClick = { movie ->
                viewModel.toggleFavorite(movie.id)
            }
        )

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            this.adapter = this@UpcomingFragment.adapter
        }

        // Обробник кліку на sticky header для прокрутки на початок
        binding.stickyHeader.setOnClickListener {
            binding.recyclerView.smoothScrollToPosition(0)
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            viewModel.refreshMovies()
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.movies.collect { movies ->
                adapter.submitList(movies)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.isLoading.collect { isLoading ->
                binding.swipeRefreshLayout.isRefreshing = isLoading
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.error.collect { error ->
                error?.let {
                    android.widget.Toast.makeText(
                        requireContext(),
                        "Помилка: $it",
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun navigateToDetail(movieId: Int) {
        val bundle = Bundle().apply {
            putInt("movieId", movieId)
        }
        findNavController().navigate(R.id.detailFragment, bundle)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

