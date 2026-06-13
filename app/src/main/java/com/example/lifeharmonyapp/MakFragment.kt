package com.example.lifeharmonyapp.com.example.lifeharmonyapp

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.lifeharmonyapp.R
import com.example.lifeharmonyapp.databinding.FragmentMakBinding

class MakFragment : Fragment(R.layout.fragment_mak) {

    private var _binding: FragmentMakBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentMakBinding.bind(view)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        // Настройка кликов для всех 6 карт
        val cards = listOf(
            binding.card1, binding.card2, binding.card3,
            binding.card4, binding.card5, binding.card6
        )

        cards.forEachIndexed { index, card ->
            card.root.setOnClickListener {
                onCardSelected(index + 1)
            }
        }
    }

    private fun onCardSelected(cardId: Int) {
        // Создаем bundle для передачи ID карты, если нужно
        val bundle = Bundle().apply {
            putInt("selected_card_id", cardId)
        }

        // Переход на экран анимации
        // Замените R.id.action_makFragment_to_makFanFragment на ваш ID действия из nav_graph
        findNavController().navigate(
            R.id.action_makFragment_to_makFanFragment,
            bundle
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}