package com.example.lifeharmonyapp.com.example.lifeharmonyapp

import android.os.Bundle
import android.view.View
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.example.lifeharmonyapp.R
import com.example.lifeharmonyapp.com.example.lifeharmonyapp.data.model.Meditation
import com.example.lifeharmonyapp.databinding.FragmentMeditationDetailBinding

class MeditationDetailFragment : BottomSheetDialogFragment(R.layout.fragment_meditation_detail) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentMeditationDetailBinding.bind(view)

        // Получаем объект медитации
        val meditation = arguments?.getParcelable<Meditation>("meditation_key")

        meditation?.let {
            binding.tvTitle.text = it.title
            binding.tvDescription.text = it.description
            binding.tvBenefits.text = it.benefits
            binding.ivCover.setImageResource(it.imageResId)
        }
    }
}