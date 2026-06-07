package com.example.lifeharmonyapp

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.lifeharmonyapp.databinding.FragmentCourseDetailsBinding

class CourseDetailsFragment : Fragment(R.layout.fragment_course_details) {

    private var _binding: FragmentCourseDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BalanceViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentCourseDetailsBinding.bind(view)

        // Получаем ID из аргументов
        val courseId = arguments?.getString("COURSE_ID") ?: return
        val course = viewModel.getCourseById(courseId)

        course?.let {
            binding.tvTitle.text = it.title
            binding.tvDescription.text = it.description
            //binding.tvDescription.setLineSpacing(0f, 1.2f)
            binding.ivCourseImage.setImageResource(it.imageResId ?: R.drawable.placeholder_image)
        }

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnJoin.setOnClickListener {
            viewModel.startCourse(courseId)
            // Можно добавить сообщение, что курс начат
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}