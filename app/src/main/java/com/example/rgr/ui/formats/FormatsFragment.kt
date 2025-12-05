package com.example.rgr.ui.formats

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rgr.databinding.FragmentFormatsBinding
import androidx.fragment.app.Fragment

class FormatsFragment : Fragment() {

    private var _binding: FragmentFormatsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFormatsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Інформація про формати тепер відображається в layout
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

