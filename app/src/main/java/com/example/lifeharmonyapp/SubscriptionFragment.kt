package com.example.lifeharmonyapp

import android.graphics.Paint
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.lifeharmonyapp.databinding.FragmentSubscriptionBinding

class SubscriptionFragment : Fragment(R.layout.fragment_subscription) {

    private var _binding: FragmentSubscriptionBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentSubscriptionBinding.bind(view)

        // Зачёркиваем старую цену для тарифа "1 МЕСЯЦ"
        binding.tvOldPriceMonth.paintFlags = binding.tvOldPriceMonth.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

        // Зачёркиваем старую цену для тарифа "1 ГОД"
        binding.tvOldPriceYear.paintFlags = binding.tvOldPriceYear.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        binding.btnClose.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnPayMonth.setOnClickListener {
            Toast.makeText(
                requireContext(),
                "Выбран тариф: 1 месяц за 500 ₽",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.btnPayYear.setOnClickListener {
            Toast.makeText(
                requireContext(),
                "Выбран тариф: 1 год за 5000 ₽",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}