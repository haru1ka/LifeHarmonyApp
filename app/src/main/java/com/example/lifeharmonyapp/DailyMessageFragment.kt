package com.example.lifeharmonyapp.com.example.lifeharmonyapp

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.lifeharmonyapp.R
import com.example.lifeharmonyapp.databinding.FragmentDailyMessageBinding

class DailyMessageFragment : Fragment(R.layout.fragment_daily_message) {

    private var _binding: FragmentDailyMessageBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentDailyMessageBinding.bind(view)

        view.setOnClickListener {
            // Возврат на предыдущий экран
            findNavController().popBackStack()
        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}