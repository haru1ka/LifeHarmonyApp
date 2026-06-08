package com.example.lifeharmonyapp.com.example.lifeharmonyapp

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.lifeharmonyapp.BalanceViewModel
import com.example.lifeharmonyapp.R
import com.example.lifeharmonyapp.data.model.Course
import com.example.lifeharmonyapp.databinding.FragmentCoursesListBinding
import com.example.lifeharmonyapp.ui.adapter.CourseAdapter
import com.google.android.material.tabs.TabLayout

class CoursesFragment : Fragment(R.layout.fragment_courses_list) {

    private var _binding: FragmentCoursesListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BalanceViewModel by activityViewModels()

    private var currentSphereName: String = ""

    private lateinit var mainAdapter: CourseAdapter
    private lateinit var startedAdapter: CourseAdapter
    private lateinit var completedAdapter: CourseAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.getString("sphere_name")?.let {
            currentSphereName = it
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentCoursesListBinding.bind(view)

        // Инициализация адаптеров
        mainAdapter = CourseAdapter(emptyList()) { navigateToDetails(it) }
        startedAdapter = CourseAdapter(emptyList()) { navigateToDetails(it) }
        completedAdapter = CourseAdapter(emptyList()) { navigateToDetails(it) }

        binding.rvCourses.adapter = mainAdapter
        binding.rvStarted.adapter = startedAdapter
        binding.rvCompleted.adapter = completedAdapter


        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                updateVisibility(tab?.position ?: 0)
                loadData()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        loadData()
    }

    private fun updateVisibility(pos: Int) {
        val isMyCourses = pos == 1
        binding.rvCourses.visibility = if (isMyCourses) View.GONE else View.VISIBLE
        binding.containerMyCourses.visibility = if (isMyCourses) View.VISIBLE else View.GONE
    }

    private fun loadData() {
        val allCourses = viewModel.getApprovedCoursesForSphere(currentSphereName)
        allCourses.forEach {
            android.util.Log.d("COURSE_STATUS", "Курс: ${it.title}, Начат: ${it.isStarted}, Пройден: ${it.isCompleted}")
        }

        if (binding.tabLayout.selectedTabPosition == 0) {
            mainAdapter.updateData(allCourses)
        } else {
            val started = allCourses.filter { it.isStarted && !it.isCompleted }
            val completed = allCourses.filter { it.isCompleted }

            android.util.Log.d("DEBUG_COUNTS", "Начатых: ${started.size}, Пройденных: ${completed.size}")

            startedAdapter.updateData(started)
            completedAdapter.updateData(completed)
        }
    }

    private fun navigateToDetails(course: Course) {
        val bundle = Bundle().apply {
            putString("COURSE_ID", course.id)
        }
        findNavController().navigate(R.id.action_coursesFragment_to_courseDetailsFragment, bundle)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}