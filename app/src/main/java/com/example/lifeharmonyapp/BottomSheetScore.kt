// ДИАЛОГ ОЦЕНКИ КОЛЕСА: пошаговая шторка со слайдером (от 1 до 10) и вопросами для обновления баланса всех сфер жизни
package com.example.lifeharmonyapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import com.example.lifeharmonyapp.databinding.LayoutScoreBottomSheetBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class ScoreBottomSheetFragment(
    private val sectorsList: List<Sector>,
    private val onFinish: (List<Sector>) -> Unit
) : BottomSheetDialogFragment() {

    private var _binding: LayoutScoreBottomSheetBinding? = null
    private val binding get() = _binding!!
    private var currentIdx = 0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = LayoutScoreBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Копируем список, чтобы изменения применялись только при завершении
        binding.wheelView.sectors = sectorsList.toMutableList()

        updateUi()


        binding.scoreSlider.addOnChangeListener { slider, value, fromUser ->
            val progress = (value - slider.valueFrom) / (slider.valueTo - slider.valueFrom)

            // Обновляем текст
            binding.tvCurrentScore.text = "${value.toInt()} / 10"

            // Двигаем визуальный Thumb программно
            val params = binding.sliderThumb.layoutParams as ConstraintLayout.LayoutParams
            params.horizontalBias = progress
            binding.sliderThumb.layoutParams = params

            // Обновляем колесо
            binding.wheelView.updateState(currentIdx, value.toInt())
        }

        binding.btnNext.setOnClickListener {
            if (currentIdx < binding.wheelView.sectors.size - 1) {
                currentIdx++
                updateUi()
            } else {
                onFinish(binding.wheelView.sectors)
                dismiss()
            }
        }
    }

    private fun updateUi() {
        val sector = binding.wheelView.sectors[currentIdx]
        binding.tvTitle.text = sector.title.uppercase()
        binding.tvQuestions.text = sector.questions.joinToString("\n\n")
        binding.scoreSlider.value = sector.score.toFloat()
        binding.tvCurrentScore.text = "${sector.score} / 10"

        // Визуально переключаем активный сектор на колесе
        binding.wheelView.updateState(currentIdx, sector.score)

        if (currentIdx == binding.wheelView.sectors.size - 1) {
            binding.btnNext.text = "ГОТОВО"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}