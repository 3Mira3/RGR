package com.example.rgr.ui.about

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rgr.databinding.FragmentAboutBinding
import androidx.fragment.app.Fragment

class AboutFragment : Fragment() {

    private var _binding: FragmentAboutBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAboutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Інформація про кінотеатр
        binding.addressText.text = "Адреса: проспект Левка Лук'яненка, 74, Чернігів"
        binding.phoneText.text = "Телефон: 0 800 505 333"
        binding.workingHoursText.text = """
            Розклад роботи:
            Пн-Нд: 10:00 - 02:00
        """.trimIndent()

        binding.phoneText.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:0800505333"))
            startActivity(intent)
        }

        binding.evacuationPlanText.text = """
            Інструкції з евакуації:
            
            1. При виникненні пожежі або іншої небезпеки залиште зал
            2. Рухайтесь до найближчого виходу (дивіться план вище)
            3. Не використовуйте ліфти
            4. Дотримуйтесь вказівок персоналу
            5. Зберігайте спокій та допомагайте іншим
        """.trimIndent()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

