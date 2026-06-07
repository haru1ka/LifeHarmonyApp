package com.example.lifeharmonyapp.com.example.lifeharmonyapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.lifeharmonyapp.BalanceViewModel
import com.example.lifeharmonyapp.R
import com.example.lifeharmonyapp.data.model.Course
import com.example.lifeharmonyapp.databinding.FragmentCoursesListBinding
import com.example.lifeharmonyapp.ui.adapter.CourseAdapter
import com.google.android.material.tabs.TabLayout

class CoursesFragment : Fragment() {

    private var _binding: FragmentCoursesListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BalanceViewModel by activityViewModels()

    private lateinit var courseAdapter: CourseAdapter

    private var currentSphereName: String = "ЛИЧНОСТНЫЙ РОСТ"

    private var currentTabPosition = 0


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Исправлено: теперь ищем ключ "sphere_name"
        arguments?.getString("sphere_name")?.let {
            currentSphereName = it
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCoursesListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvSphereTitle.text = "КУРСЫ"

        setupRecyclerView()
        setupTabLayout()
        setupSearchView()

        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        loadAndFilterData()


    }

    private fun setupRecyclerView() {
        // Передаем лямбду, которая будет срабатывать при клике
        courseAdapter = CourseAdapter(emptyList()) { selectedCourse ->
            // Здесь мы обрабатываем навигацию
            val bundle = Bundle().apply {
                putString("COURSE_ID", selectedCourse.id)
            }

            // Переход на экран деталей курса
            // Убедитесь, что ID действия совпадает с тем, что в вашем nav_graph.xml
            findNavController().navigate(
                R.id.action_coursesFragment_to_courseDetailsFragment,
                bundle
            )
        }

        binding.rvCourses.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = courseAdapter
            setHasFixedSize(true)
        }
    }

    private fun setupTabLayout() {
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                tab?.let {
                    currentTabPosition = it.position
                    loadAndFilterData()
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                loadAndFilterData(newText.orEmpty())
                return true
            }
        })
    }

    private fun loadAndFilterData(query: String = binding.searchView.query.toString()) {
        val coursesFromVm = viewModel.getApprovedCoursesForSphere(currentSphereName)

        var filteredList = when (currentTabPosition) {
            0 -> coursesFromVm.filter { !it.isStarted }
            1 -> coursesFromVm.filter { it.isStarted }
            else -> coursesFromVm
        }

        if (query.isNotEmpty()) {
            filteredList = filteredList.filter { it.title.contains(query, ignoreCase = true) }
        }

        courseAdapter.updateData(filteredList)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}