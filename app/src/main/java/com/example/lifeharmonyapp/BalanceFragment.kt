// КОММЕНТАРИЙ
// Главный экран вкладки «Баланс». Отвечает за:
// 1. Отображение интерактивного Колеса баланса (wheelView) и расчет среднего балла.
// 2. Обработку кликов по секторам колеса и динамическое обновление UI (тексты, прогресс-бары).
// 3. Вызов Bottom Sheet диалога (ScoreBottomSheetFragment) для изменения оценок сфер.
// 4. Навигацию на отдельные экраны детальной информации по сферам (Здоровье, Карьера и т.д.)
//    с передачей текущего балла через Bundle.
package com.example.lifeharmonyapp.ui.balance

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.lifeharmonyapp.R
import com.example.lifeharmonyapp.BalanceViewModel
import com.example.lifeharmonyapp.ScoreBottomSheetFragment
import com.example.lifeharmonyapp.com.example.lifeharmonyapp.LifeSphere
import com.example.lifeharmonyapp.databinding.FragmentBalanceBinding

class BalanceFragment : Fragment(R.layout.fragment_balance) {

    private var _binding: FragmentBalanceBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BalanceViewModel by activityViewModels()
    private var currentActiveSphere: LifeSphere = LifeSphere.PERSONAL_GROWTH

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentBalanceBinding.bind(view)

        binding.wheelView.sectors = viewModel.sectorsList.toMutableList()

        val initialIndex = viewModel.sectorsList.indexOfFirst { it.title.uppercase() == "ЛИЧНОСТНЫЙ РОСТ" }
        val startIndex = if (initialIndex != -1) initialIndex else 0

        binding.wheelView.currentActiveIndex = startIndex
        updateUi(startIndex)

        binding.wheelView.onSectorClickListener = { index ->
            binding.wheelView.currentActiveIndex = index
            binding.wheelView.invalidate()

            val selectedSector = viewModel.sectorsList[index]

            currentActiveSphere = when (selectedSector.title.uppercase()) {
                "ЛИЧНОСТНЫЙ РОСТ" -> LifeSphere.PERSONAL_GROWTH
                "ОТНОШЕНИЯ"       -> LifeSphere.RELATIONSHIPS
                "ЗДОРОВЬЕ"         -> LifeSphere.HEALTH
                "КАРЬЕРА"          -> LifeSphere.CAREER
                "ЯРКОСТЬ ЖИЗНИ"    -> LifeSphere.BRIGHTNESS_OF_LIFE
                "ДУХОВНОСТЬ"      -> LifeSphere.SPIRITUALITY
                else              -> LifeSphere.PERSONAL_GROWTH
            }

            updateUi(index)
        }

        binding.pbCircleProgress.setOnClickListener {
            navigateToActiveSphereScreen()
        }

        binding.ivProgressIcon.setOnClickListener {
            navigateToActiveSphereScreen()
        }

        binding.btnUpdateWheel.setOnClickListener {
            val sheet = ScoreBottomSheetFragment(binding.wheelView.sectors) { updatedSectors ->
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
        if (allSectors.isEmpty() || index !in allSectors.indices) return
        val sector = allSectors[index]

        binding.tvSectorTitle.text = sector.title.uppercase()
        binding.tvSectorDesc.text = sector.description

        val balancePercent = sector.score * 10
        binding.tvBalancePercent.text = "$balancePercent%"

        val totalScore = allSectors.sumOf { it.score }
        val averageScore = totalScore.toFloat() / allSectors.size
        binding.tvProgressScore.text = String.format("%.1f", averageScore)

        binding.ivProgressIcon.setImageResource(sector.iconResId)
        binding.pbCircleProgress.progress = sector.score

        binding.tvScoreIndicator.text = "${sector.score} из 10"
        binding.pbHorizontalScore.progress = sector.score
    }

    private fun navigateToActiveSphereScreen() {
        val sectorName = when (currentActiveSphere) {
            LifeSphere.PERSONAL_GROWTH -> "ЛИЧНОСТНЫЙ РОСТ"
            LifeSphere.RELATIONSHIPS -> "ОТНОШЕНИЯ"
            LifeSphere.HEALTH -> "ЗДОРОВЬЕ"
            LifeSphere.CAREER -> "КАРЬЕРА"
            LifeSphere.BRIGHTNESS_OF_LIFE -> "ЯРКОСТЬ ЖИЗНИ"
            LifeSphere.SPIRITUALITY -> "ДУХОВНОСТЬ"
        }

        val score = viewModel.sectorsList.find { it.title.uppercase() == sectorName.uppercase() }?.score ?: 5

        val bundle = Bundle().apply {
            putInt("score", score)
        }

        val destinationId = when (currentActiveSphere) {
            LifeSphere.PERSONAL_GROWTH -> R.id.PersonalGrowthFragment
            LifeSphere.RELATIONSHIPS -> R.id.RelationshipsFragment
            LifeSphere.HEALTH -> R.id.HealthFragment
            LifeSphere.CAREER -> R.id.CareerFragment
            LifeSphere.BRIGHTNESS_OF_LIFE -> R.id.BrightnessLifeFragment
            LifeSphere.SPIRITUALITY -> R.id.spiritualityFragment
        }

        findNavController().navigate(destinationId, bundle)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}