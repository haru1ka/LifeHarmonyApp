// ЭКРАН ПОШАГОВОГО ТЕСТА: управляет последовательной оценкой сфер жизни, динамически обновляя размер секторов на BalanceWheelView через ползунок Slider

package com.example.lifeharmonyapp
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.lifeharmonyapp.databinding.FragmentStepBinding

class StepFragment : Fragment(R.layout.fragment_step) {

    private var currentIdx = 0
    private var _binding: FragmentStepBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentStepBinding.bind(view)

        updateUi()

        binding.scoreSlider.addOnChangeListener { _, value, _ ->
            // Обновляем состояние во View (размер сектора и иконку в центре)
            binding.wheelView.updateState(currentIdx, value.toInt())
        }

        binding.btnNext.setOnClickListener {
            if (currentIdx < binding.wheelView.sectors.size - 1) {
                currentIdx++
                updateUi()
                // Синхронизируем View с новым индексом сферы
                binding.wheelView.updateState(currentIdx, binding.wheelView.sectors[currentIdx].score)
            }
        }
    }

    private fun updateUi() {
        val sector = binding.wheelView.sectors[currentIdx]
        binding.tvTitle.text = sector.title.uppercase()
        binding.tvQuestions.text = sector.questions.joinToString("\n\n")
        binding.scoreSlider.value = sector.score.toFloat()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}