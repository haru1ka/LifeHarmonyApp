package com.example.lifeharmonyapp.ui.lessons

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lifeharmonyapp.BalanceViewModel
import com.example.lifeharmonyapp.R
import com.example.lifeharmonyapp.SubscriptionBottomSheet
import com.example.lifeharmonyapp.databinding.FragmentCourseLessonsBinding
import com.example.lifeharmonyapp.ui.adapter.LessonAdapter

class CourseLessonsFragment : Fragment(R.layout.fragment_course_lessons) {

    private var _binding: FragmentCourseLessonsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: BalanceViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentCourseLessonsBinding.bind(view)
        binding.rvLessons.layoutManager = LinearLayoutManager(requireContext())

        val courseId = arguments?.getString("COURSE_ID")
        setupAdapter(courseId)

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }
    }

    private fun setupAdapter(courseId: String?) {
        val course = viewModel.getCourseById(courseId ?: "") ?: return

        binding.tvCourseTitle.text = course.title

        binding.rvLessons.adapter = LessonAdapter(
            lessons = course.lessons,
            onLessonClick = { lesson ->
                if (lesson.isLocked) {
                    val bottomSheet = SubscriptionBottomSheet {
                        viewModel.unlockAllLessons(course.id)
                        setupAdapter(courseId)
                    }
                    bottomSheet.show(parentFragmentManager, "SubscriptionDialog")
                } else {
                    Toast.makeText(requireContext(), "Урок: ${lesson.title}", Toast.LENGTH_SHORT).show()
                }
            },
            onToggleComplete = { lesson ->
                viewModel.updateLessonCompletion(course.id, lesson.id, !lesson.isCompleted)
                setupAdapter(courseId)
            }
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}