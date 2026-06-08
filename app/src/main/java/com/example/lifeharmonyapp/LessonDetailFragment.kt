package com.example.lifeharmonyapp // Убедитесь, что пакет верный

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.lifeharmonyapp.com.example.lifeharmonyapp.data.model.LessonBlock
import com.example.lifeharmonyapp.databinding.FragmentLessonDetailBinding

class LessonDetailFragment : Fragment(R.layout.fragment_lesson_detail) {
    private var _binding: FragmentLessonDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: BalanceViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentLessonDetailBinding.bind(view)

        val lessonId = arguments?.getString("LESSON_ID") ?: return

        val detail = viewModel.getLessonDetail(lessonId)

        binding.tvLessonTitle.text = detail.title
        binding.tvHomework.text = detail.homework
        val descriptionBlock = detail.blocks.find { it is LessonBlock.Text }
        if (descriptionBlock is LessonBlock.Text) {
            binding.tvDescription.text = descriptionBlock.content
        }

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}