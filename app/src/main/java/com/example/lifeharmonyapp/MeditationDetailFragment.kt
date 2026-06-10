package com.example.lifeharmonyapp.com.example.lifeharmonyapp

import android.os.Bundle
import android.view.View
import androidx.navigation.findNavController
import androidx.navigation.fragment.findNavController
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.example.lifeharmonyapp.R
import com.example.lifeharmonyapp.com.example.lifeharmonyapp.data.model.Meditation
import com.example.lifeharmonyapp.databinding.FragmentMeditationDetailBinding

class MeditationDetailFragment : BottomSheetDialogFragment(R.layout.fragment_meditation_detail) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentMeditationDetailBinding.bind(view)

        val meditation = arguments?.getParcelable<Meditation>("meditation_key")

        meditation?.let {
            binding.tvTitle.text = it.title
            binding.tvDuration.text = "${it.durationMinutes} минут"
            binding.ivCover.setImageResource(it.imageResId)
            binding.tvAuthorName.text = it.authorName
            binding.ivAuthorAvatar.setImageResource(it.authorAvatarResId)

            binding.tvPlayText.text = "МЕДИТАЦИЯ «${it.title.uppercase()}»"

            binding.tvDescription.text = it.description
            binding.tvBenefits.text = it.benefits

            // Установка слушателя нажатия ОДИН РАЗ
            binding.btnPlay.setOnClickListener { _ ->
                val bundle = Bundle().apply {
                    putParcelable("meditation_key", it)
                }

                dismiss()

                try {
                    requireActivity().findNavController(R.id.nav_host_fragment)
                        .navigate(R.id.playerFragment, bundle)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}