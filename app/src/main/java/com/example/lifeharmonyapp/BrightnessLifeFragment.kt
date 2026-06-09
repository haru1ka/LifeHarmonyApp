// ЭКРАН СФЕРЫ «ЯРКОСТЬ ЖИЗНИ»: детальный просмотр оценки сферы с визуальной линейкой из 10 закрашенных иконок-индикаторов

package com.example.lifeharmonyapp.ui.brignessLife

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.core.graphics.BlendModeColorFilterCompat
import androidx.core.graphics.BlendModeCompat
import androidx.navigation.fragment.findNavController
import com.example.lifeharmonyapp.R
import com.example.lifeharmonyapp.BalanceViewModel
import com.example.lifeharmonyapp.databinding.FragmentBrightnessLifeBinding

class BrightnessLifeFragment : Fragment() {

    private var _binding: FragmentBrightnessLifeBinding? = null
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
        _binding = FragmentBrightnessLifeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initializeProgressIcons()
        setupClickListeners()

        val currentScore = viewModel.sectorsList.find { it.title.uppercase() == "ЯРКОСТЬ ЖИЗНИ" }?.score ?: 5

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

        // ДОБАВЛЕНА ЛОГИКА СОХРАНЕНИЯ:
        progressIcons.forEachIndexed { index, view ->
            view.setOnClickListener {
                val newScore = index + 1

                // 1. Обновляем визуальное отображение
                updateProgressIcons(newScore)
                binding.pbCircleProgress.progress = newScore

                // 2. Отправляем в базу данных
                viewModel.saveScore("ЯРКОСТЬ ЖИЗНИ", newScore)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}