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
import com.example.lifeharmonyapp.data.model.Lesson
import com.example.lifeharmonyapp.databinding.FragmentCourseLessonsBinding
import com.example.lifeharmonyapp.ui.adapter.LessonAdapter

class CourseLessonsFragment : Fragment(R.layout.fragment_course_lessons) {

    private var _binding: FragmentCourseLessonsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BalanceViewModel by activityViewModels()

    // Храним ссылку на адаптер, чтобы обновлять его без пересоздания
    private lateinit var lessonAdapter: LessonAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentCourseLessonsBinding.bind(view)

        val courseId = arguments?.getString("COURSE_ID")

        setupRecyclerView(courseId)
        refreshData(courseId)

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }
    }

    private fun setupRecyclerView(courseId: String?) {
        binding.rvLessons.layoutManager = LinearLayoutManager(requireContext())

        // Инициализируем адаптер один раз
        lessonAdapter = LessonAdapter(
            lessons = emptyList(),
            onLessonClick = { lesson -> handleLessonClick(lesson, courseId) },
            onToggleComplete = { lesson -> handleToggleComplete(lesson, courseId) }
        )
        binding.rvLessons.adapter = lessonAdapter
    }

    private fun refreshData(courseId: String?) {
        val course = viewModel.getCourseById(courseId ?: "") ?: return
        binding.tvCourseTitle.text = course.title

        // Обновляем данные в существующем адаптере
        // Убедитесь, что в LessonAdapter есть метод для обновления списка
        // Либо пересоздайте адаптер, если вы еще не добавили метод обновления
        binding.rvLessons.adapter = LessonAdapter(
            lessons = course.lessons,
            onLessonClick = { lesson -> handleLessonClick(lesson, courseId) },
            onToggleComplete = { lesson -> handleToggleComplete(lesson, courseId) }
        )
    }

    private fun handleLessonClick(lesson: Lesson, courseId: String?) {
        if (lesson.isLocked) {
            val bottomSheet = SubscriptionBottomSheet {
                viewModel.unlockAllLessons(courseId ?: "")
                refreshData(courseId)
            }
            bottomSheet.show(parentFragmentManager, "SubscriptionDialog")
        } else {
            // ПЕРЕХОД НА ЭКРАН УРОКА
            val bundle = Bundle().apply {
                putString("LESSON_ID", lesson.id) // Передаем ID урока
            }
            // Замените R.id.action_to_lesson_detail на ваш ID действия из nav_graph
            findNavController().navigate(R.id.action_courseLessonsFragment_to_lessonDetailFragment, bundle)
        }
    }

    private fun handleToggleComplete(lesson: Lesson, courseId: String?) {
        viewModel.updateLessonCompletion(courseId ?: "", lesson.id, !lesson.isCompleted)
        refreshData(courseId) // Обновляем UI после изменения статуса
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}