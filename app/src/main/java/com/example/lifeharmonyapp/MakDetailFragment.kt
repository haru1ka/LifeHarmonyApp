package com.example.lifeharmonyapp.com.example.lifeharmonyapp

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.lifeharmonyapp.R
import com.example.lifeharmonyapp.databinding.FragmentMakDetailBinding
import androidx.navigation.fragment.findNavController

class MakDetailFragment : Fragment(R.layout.fragment_mak_detail) {

    private var _binding: FragmentMakDetailBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentMakDetailBinding.bind(view)

        // Анимация плавного появления
        binding.mainCard.alpha = 0f
        binding.mainCard.animate().alpha(1f).setDuration(600).start()

        binding.btnClose.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}