package com.example.lifeharmonyapp.com.example.lifeharmonyapp.spheres

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.graphics.BlendModeColorFilterCompat
import androidx.core.graphics.BlendModeCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.lifeharmonyapp.BalanceViewModel
import com.example.lifeharmonyapp.R
import com.example.lifeharmonyapp.databinding.FragmentPersonalGrowthBinding

class PersonalGrowthFragment : Fragment() {

    private var _binding: FragmentPersonalGrowthBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BalanceViewModel by activityViewModels()

    private lateinit var progressIcons: List<View>

    private val filledColor = Color.parseColor("#67370C")
    private val emptyColor = Color.parseColor("#E5D8C5")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPersonalGrowthBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initializeProgressIcons()
        setupClickListeners()

        val currentScore = viewModel.sectorsList.find { it.title.uppercase() == "ЛИЧНОСТНЫЙ РОСТ" }?.score ?: 5

        updateProgressIcons(currentScore)

        binding.pbCircleProgress.progress = currentScore
    }

    private fun initializeProgressIcons() {
        progressIcons = listOf(
            binding.ivIcon1, binding.ivIcon2, binding.ivIcon3, binding.ivIcon4, binding.ivIcon5,
            binding.ivIcon6, binding.ivIcon7, binding.ivIcon8, binding.ivIcon9, binding.ivIcon10
        )
    }

    private fun updateProgressIcons(score: Int) {
        if (!::progressIcons.isInitialized) return

        progressIcons.forEachIndexed { index, view ->
            val imageView = view as? ImageView ?: return@forEachIndexed
            val colorToApply = if (index < score) filledColor else emptyColor

            val colorFilter = BlendModeColorFilterCompat.createBlendModeColorFilterCompat(
                colorToApply,
                BlendModeCompat.SRC_IN
            )

            imageView.drawable?.colorFilter = colorFilter
        }
    }

    private fun setupClickListeners() {
        binding.btnClose.setOnClickListener {
            findNavController().navigateUp()
        }
        binding.cardCourses.setOnClickListener {
            val bundle = Bundle().apply {
                putString("sphere_name", "ЛИЧНОСТНЫЙ РОСТ")
            }
            findNavController().navigate(R.id.action_global_coursesFragment, bundle)
        }
        binding.cardMeditations.setOnClickListener {
            val bundle = Bundle().apply {
                putString("sphere_name", "ЛИЧНОСТНЫЙ РОСТ")
            }
            findNavController().navigate(R.id.action_global_meditationsFragment, bundle)
        }

        // --- ЛОГИКА СОХРАНЕНИЯ ОЦЕНКИ ДЛЯ ЛИЧНОСТНОГО РОСТА ---
        progressIcons.forEachIndexed { index, view ->
            view.setOnClickListener {
                val newScore = index + 1

                // Сохраняем в БД и обновляем ViewModel
                viewModel.saveScoreToDb(requireContext(), "ЛИЧНОСТНЫЙ РОСТ", newScore)

                // Обновляем визуализацию
                updateProgressIcons(newScore)
                binding.pbCircleProgress.progress = newScore
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}