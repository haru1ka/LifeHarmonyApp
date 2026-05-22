package com.example.lifeharmonyapp

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.lifeharmonyapp.databinding.FragmentBalanceBinding

class BalanceFragment : Fragment(R.layout.fragment_balance) {
    private var _binding: FragmentBalanceBinding? = null
    private val binding get() = _binding!!
    private val viewModel: BalanceViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentBalanceBinding.bind(view)

        /* Инициализация данных (пример)
        //binding.wheelView.sectors = mutableListOf(
            Sector("ЛИЧНОСТНЫЙ РОСТ", listOf("Вы регулярно узнаете новое, что расширяет ваш кругозор? \n" +
                    "Вы целенаправленно развиваете новые навыки или улучшаете старые? \n" +
                    "Какие ваши сильные стороны и зоны роста? \n" +
                    "Вы анализируете свои поступки и извлекаете из них уроки?\n" +
                    "Вы чувствуете, что становитесь более осознанным \n" +
                    "и эмоционально зрелым человеком?",), "Здоровье — это состояние полного физического и душевного благополучия.", 7, -90f, R.drawable.ic_heart,iconWidthDp = 28, iconHeightDp = 28),
            Sector("Здоровье", listOf("Как ваше самочувствие?", "Спите ли вы 8 часов?"), "Здоровье — это состояние полного физического и душевного благополучия.", 7, -30f, R.drawable.ic_education_thin,iconWidthDp = 39, iconHeightDp = 28),
            Sector("Здоровье", listOf("Как ваше самочувствие?", "Спите ли вы 8 часов?"), "Здоровье — это состояние полного физического и душевного благополучия.", 7, 30f, R.drawable.ic_yogi,iconWidthDp = 35, iconHeightDp = 28),
            Sector("Здоровье", listOf("Как ваше самочувствие?", "Спите ли вы 8 часов?"), "Здоровье — это состояние полного физического и душевного благополучия.", 7, 90f, R.drawable.ic_plane,iconWidthDp = 25, iconHeightDp = 28),
            Sector("Здоровье", listOf("Как ваше самочувствие?", "Спите ли вы 8 часов?"), "Здоровье — это состояние полного физического и душевного благополучия.", 7, 150f, R.drawable.ic_money,iconWidthDp = 20, iconHeightDp = 28),
            Sector("Здоровье", listOf("Как ваше самочувствие?", "Спите ли вы 8 часов?"), "Здоровье — это состояние полного физического и душевного благополучия.", 7, 210f, R.drawable.ic_fitnes,iconWidthDp = 22, iconHeightDp = 32),
            // Добавьте остальные 5 сфер аналогично
        )
        */
        binding.wheelView.sectors = viewModel.sectorsList.toMutableList()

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
                // Сохраняем измененные оценки в общую ViewModel!
                viewModel.sectorsList = updatedSectors

                binding.wheelView.sectors = updatedSectors.toMutableList()
                binding.wheelView.invalidate()
                updateUi(binding.wheelView.currentActiveIndex)
            }
            sheet.show(parentFragmentManager, "FullUpdate")
        }
    }

    private fun updateUi(index: Int) {
        val allSectors = binding.wheelView.sectors
        val sector = allSectors[index]

        // 1. Обновляем белую карточку с описанием
        binding.tvSectorTitle.text = sector.title.uppercase()
        binding.tvSectorDesc.text = sector.description

        // 2. Расчёт динамического БАЛАНСА для текущей сферы (1 -> 10%, 5 -> 50%)
        val balancePercent = sector.score * 10
        binding.tvBalancePercent.text = "$balancePercent%"

        // 3. Расчёт СРЕДНЕГО арифметического по ВСЕМ сферам колеса
        val totalScore = allSectors.sumOf { it.score }
        val averageScore = totalScore.toFloat() / allSectors.size
        // Форматируем до одного знака после запятой (например, 6.2 или 5.0)
        binding.tvProgressScore.text = String.format("%.1f", averageScore)

        // 4. Обновление центрального круглого прогресс-бара
        binding.ivProgressIcon.setImageResource(sector.iconResId)
        binding.pbCircleProgress.progress = sector.score

        // 5. Обновление длинной нижней плашки
        binding.tvScoreIndicator.text = "${sector.score} из 10"
        binding.pbHorizontalScore.progress = sector.score // Заполняем бежевым цветом серую шкалу
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}