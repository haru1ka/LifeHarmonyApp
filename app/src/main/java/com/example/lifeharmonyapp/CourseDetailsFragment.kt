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

        val courseId = arguments?.getString("COURSE_ID") ?: return
        val course = viewModel.getCourseById(courseId)

        course?.let {
            binding.tvTitle.text = it.title
            binding.tvDescription.text = it.description
            //binding.tvDescription.setLineSpacing(0f, 1.2f)
            val imageToLoad = if (it.detailImageResId != 0) it.detailImageResId else (it.imageResId ?: R.drawable.placeholder_image)
            binding.ivCourseImage.setImageResource(imageToLoad)
        }

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnJoin.setOnClickListener {
            viewModel.startCourse(courseId)
            val bundle = Bundle().apply {
                putString("COURSE_ID", courseId)
            }
            findNavController().navigate(R.id.action_courseDetailsFragment_to_courseLessonsFragment, bundle)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}