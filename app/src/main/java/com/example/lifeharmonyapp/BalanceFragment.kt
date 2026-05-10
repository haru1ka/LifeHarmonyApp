package com.example.lifeharmonyapp

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.lifeharmonyapp.databinding.FragmentBalanceBinding

class BalanceFragment : Fragment(R.layout.fragment_balance) {
    private var _binding: FragmentBalanceBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentBalanceBinding.bind(view)

        // Инициализация данных (пример)
        binding.wheelView.sectors = mutableListOf(
            Sector("Здоровье", listOf("Как ваше самочувствие?", "Спите ли вы 8 часов?"), "Здоровье — это состояние полного физического и душевного благополучия.", 5, -90f, R.drawable.ic_heart),
            Sector("Здоровье", listOf("Как ваше самочувствие?", "Спите ли вы 8 часов?"), "Здоровье — это состояние полного физического и душевного благополучия.", 5, -30f, R.drawable.ic_education_thin),
            Sector("Здоровье", listOf("Как ваше самочувствие?", "Спите ли вы 8 часов?"), "Здоровье — это состояние полного физического и душевного благополучия.", 5, 30f, R.drawable.ic_yogi),
            Sector("Здоровье", listOf("Как ваше самочувствие?", "Спите ли вы 8 часов?"), "Здоровье — это состояние полного физического и душевного благополучия.", 5, 90f, R.drawable.ic_fitnes),
            Sector("Здоровье", listOf("Как ваше самочувствие?", "Спите ли вы 8 часов?"), "Здоровье — это состояние полного физического и душевного благополучия.", 5, 150f, R.drawable.ic_money),
            Sector("Здоровье", listOf("Как ваше самочувствие?", "Спите ли вы 8 часов?"), "Здоровье — это состояние полного физического и душевного благополучия.", 5, 210f, R.drawable.ic_heart),
            // Добавьте остальные 5 сфер аналогично
        )

        updateUi(0)

        // Переключение сфер по клику на само колесо
        binding.wheelView.onSectorClickListener = { index ->
            binding.wheelView.currentActiveIndex = index
            binding.wheelView.invalidate()
            updateUi(index)
        }

        // Кнопка обновления открывает BottomSheet
        binding.btnUpdateWheel.setOnClickListener {
            val sheet = ScoreBottomSheetFragment(binding.wheelView.sectors) { updatedSectors ->
                // Обновляем данные в главном колесе после закрытия шторки
                binding.wheelView.sectors = updatedSectors.toMutableList()
                binding.wheelView.invalidate()
                updateUi(binding.wheelView.currentActiveIndex)
            }
            sheet.show(parentFragmentManager, "FullUpdate")
        }
    }

    private fun updateUi(index: Int) {
        val sector = binding.wheelView.sectors[index]
        binding.tvSectorTitle.text = sector.title.uppercase()
        binding.tvSectorDesc.text = sector.description
        binding.tvAverageScore.text = "${sector.score}.0"
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}