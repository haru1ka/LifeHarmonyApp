package com.example.lifeharmonyapp
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.lifeharmonyapp.databinding.FragmentStepBinding
import com.google.android.material.slider.Slider

class StepFragment : Fragment(R.layout.fragment_step) {

    private var currentIdx = 0
    private var _binding: FragmentStepBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentStepBinding.bind(view)

        updateUi()

        binding.scoreSlider.addOnChangeListener { _, value, _ ->
            binding.wheelView.updateScore(currentIdx, value.toInt())
        }

        binding.btnNext.setOnClickListener {
            if (currentIdx < binding.wheelView.sectors.size - 1) {
                currentIdx++
                updateUi()
            } else {
                // Конец теста - переход на экран результатов
            }
        }
    }

    private fun updateUi() {
        val sector = binding.wheelView.sectors[currentIdx]
        binding.tvTitle.text = sector.title
        binding.tvQuestions.text = sector.questions.joinToString("\n\n")

        // Устанавливаем значение ползунка из текущего сектора (по умолчанию будет 5.0)
        binding.scoreSlider.value = sector.score.toFloat()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}