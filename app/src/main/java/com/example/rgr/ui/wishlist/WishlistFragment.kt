package com.example.rgr.ui.wishlist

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
import com.example.rgr.databinding.FragmentWishlistBinding
import com.example.rgr.di.AppModule
import com.example.rgr.ui.home.MovieAdapter
import kotlinx.coroutines.launch

class WishlistFragment : Fragment() {

    private var _binding: FragmentWishlistBinding? = null
    private val binding get() = _binding!!

    private val viewModel: WishlistViewModel by viewModels {
        WishlistViewModelFactory(
            AppModule.provideMoviesRepository(requireContext())
        )
    }

    private lateinit var adapter: MovieAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWishlistBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        try {
            setupRecyclerView()
            observeViewModel()
            viewModel.loadWishlist()
        } catch (e: Exception) {
            android.util.Log.e("WishlistFragment", "Error in onViewCreated", e)
            e.printStackTrace()
        }
    }

    private fun setupRecyclerView() {
        adapter = MovieAdapter(
            onItemClick = { movie ->
                navigateToDetail(movie.id)
            },
            onFavoriteClick = { movie ->
                viewModel.removeFromWishlist(movie.id)
            }
        )

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            this.adapter = this@WishlistFragment.adapter
        }

        // Обробник кліку на sticky header для прокрутки на початок
        binding.stickyHeader.setOnClickListener {
            binding.recyclerView.smoothScrollToPosition(0)
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.movies.collect { movies ->
                adapter.submitList(movies)
                binding.emptyState.visibility = if (movies.isEmpty()) View.VISIBLE else View.GONE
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

