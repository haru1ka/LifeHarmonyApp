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

        binding.btnNotice.setOnClickListener {
            findNavController().navigate(R.id.action_makFragment_to_makInstructionFragment)
        }

        val cards = listOf(
            binding.card1, binding.card2, binding.card3,
            binding.card4, binding.card5, binding.card6
        )

        cards.forEachIndexed { index, card ->
            card.root.setOnClickListener {
                onCardSelected(card.root, index + 1)
            }
        }
    }

    private fun onCardSelected(selectedCardView: View, cardId: Int) {

        val cardView = selectedCardView as? com.google.android.material.card.MaterialCardView

        if (cardView != null) {
            cardView.strokeWidth = 5 // Делаем толще для заметности
            cardView.setStrokeColor(android.content.res.ColorStateList.valueOf(
                androidx.core.content.ContextCompat.getColor(requireContext(), R.color.brown)
            ))
        }

        selectedCardView.animate()
            .translationY(-40f)
            .setDuration(300)
            .withEndAction {
                selectedCardView.postDelayed({
                    val bundle = Bundle().apply {
                        putInt("selected_card_id", cardId)
                    }
                    findNavController().navigate(
                        R.id.action_makFragment_to_makFanFragment,
                        bundle
                    )
                }, 300)
            }
            .start()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}