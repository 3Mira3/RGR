package com.example.rgr.ui.return_tickets

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rgr.databinding.FragmentReturnBinding
import androidx.fragment.app.Fragment

class ReturnFragment : Fragment() {

    private var _binding: FragmentReturnBinding? = null
    private val binding get() = _binding!!

    private val returnUrl = "https://multiplex.ua/chernigov" // Замініть на реальний URL

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReturnBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.returnButton.setOnClickListener {
            openReturnWebsite()
        }
    }

    private fun openReturnWebsite() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(returnUrl))
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

