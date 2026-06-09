package com.example.lifeharmonyapp.com.example.lifeharmonyapp

import android.os.Bundle
import android.view.View
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.lifeharmonyapp.BalanceViewModel
import com.example.lifeharmonyapp.R
import com.example.lifeharmonyapp.com.example.lifeharmonyapp.data.model.Meditation
import com.example.lifeharmonyapp.com.example.lifeharmonyapp.ui.adapter.MeditationAdapter
import com.example.lifeharmonyapp.databinding.FragmentMeditationsBinding

class MeditationsFragment : Fragment(R.layout.fragment_meditations) {

    private var _binding: FragmentMeditationsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: BalanceViewModel by activityViewModels()
    private var currentSphereName: String = ""

    private lateinit var meditationAdapter: MeditationAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 2. Считайте аргумент, переданный при навигации
        arguments?.getString("sphere_name")?.let {
            currentSphereName = it
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentMeditationsBinding.bind(view)

        setupRecyclerView()

        // Обработка кнопки назад
        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        // Загрузка тестовых данных (в будущем — из ViewModel/БД)
        loadMeditations()
        setupSearchView()
    }

    private fun setupRecyclerView() {
        meditationAdapter = MeditationAdapter(
            //onDownloadClick = { meditation ->
                // Ваша логика скачивания
            //},
            onMeditationClick = { meditation ->
                // Открываем BottomSheet
                val bottomSheet = MeditationDetailFragment().apply {
                    arguments = Bundle().apply {
                        putParcelable("meditation_key", meditation)
                    }
                }
                bottomSheet.show(parentFragmentManager, "MeditationDetail")
            }
        )
        binding.rvMeditations.adapter = meditationAdapter
    }
    private fun setupSearchView() {
        val searchEditText = binding.searchView.findViewById<android.widget.EditText>(
            androidx.appcompat.R.id.search_src_text
        )

        searchEditText?.let { editText ->
            editText.setTextColor(resources.getColor(R.color.dark_brown, null))
            editText.setHintTextColor(resources.getColor(R.color.light_grey, null))
            editText.textSize = 12f
            val typeface = ResourcesCompat.getFont(requireContext(), R.font.zen_old_mincho_regular)
            editText.typeface = typeface
        }
    }

    private fun loadMeditations() {
        // Получаем данные из ViewModel, основываясь на сфере
        val meditations = viewModel.getMeditationsForSphere(currentSphereName)

        // Передаем их в адаптер
        meditationAdapter.submitList(meditations)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}