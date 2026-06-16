package com.example.lifeharmonyapp.ui.balance

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.lifeharmonyapp.R
import com.example.lifeharmonyapp.BalanceViewModel
import com.example.lifeharmonyapp.ScoreBottomSheetFragment
import com.example.lifeharmonyapp.com.example.lifeharmonyapp.LifeSphere
import com.example.lifeharmonyapp.data.AppDatabase
import com.example.lifeharmonyapp.data.model.WheelScore
import com.example.lifeharmonyapp.databinding.FragmentBalanceBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BalanceFragment : Fragment(R.layout.fragment_balance) {

    private var _binding: FragmentBalanceBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BalanceViewModel by activityViewModels()
    private var currentActiveSphere: LifeSphere = LifeSphere.PERSONAL_GROWTH

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentBalanceBinding.bind(view)

        loadSectorsFromDb()

        binding.wheelView.sectors = viewModel.sectorsList.toMutableList()

        val initialIndex = viewModel.sectorsList.indexOfFirst { it.title.equals("ЛИЧНОСТНЫЙ РОСТ", ignoreCase = true) }
        val startIndex = if (initialIndex != -1) initialIndex else 0

        binding.wheelView.currentActiveIndex = startIndex
        updateUi(startIndex)

        binding.wheelView.onSectorClickListener = { index ->
            binding.wheelView.currentActiveIndex = index
            binding.wheelView.invalidate()

            val selectedSector = viewModel.sectorsList[index]
            currentActiveSphere = when {
                selectedSector.title.equals("ЛИЧНОСТНЫЙ РОСТ", true) -> LifeSphere.PERSONAL_GROWTH
                selectedSector.title.equals("ОТНОШЕНИЯ", true) -> LifeSphere.RELATIONSHIPS
                selectedSector.title.equals("ЗДОРОВЬЕ", true) -> LifeSphere.HEALTH
                selectedSector.title.equals("КАРЬЕРА", true) -> LifeSphere.CAREER
                selectedSector.title.equals("ЯРКОСТЬ ЖИЗНИ", true) -> LifeSphere.BRIGHTNESS_OF_LIFE
                selectedSector.title.equals("ДУХОВНОСТЬ", true) -> LifeSphere.SPIRITUALITY
                else -> LifeSphere.PERSONAL_GROWTH
            }
            updateUi(index)
        }

        binding.pbCircleProgress.setOnClickListener { navigateToActiveSphereScreen() }
        binding.ivProgressIcon.setOnClickListener { navigateToActiveSphereScreen() }

        binding.btnUpdateWheel.setOnClickListener {
            val sheet = ScoreBottomSheetFragment(binding.wheelView.sectors) { updatedSectors ->
                viewModel.sectorsList = updatedSectors
                binding.wheelView.sectors = updatedSectors.toMutableList()
                binding.wheelView.invalidate()
                updateUi(binding.wheelView.currentActiveIndex)
                saveSectorsToDb(updatedSectors)
            }
            sheet.show(parentFragmentManager, "FullUpdate")
        }
    }

    private fun loadSectorsFromDb() {
        lifecycleScope.launch(Dispatchers.IO) {
            val db = AppDatabase.getDatabase(requireContext())
            val savedScores = db.wheelDao().getLatestScores()

            if (savedScores.isNotEmpty()) {
                withContext(Dispatchers.Main) {
                    val updatedSectors = viewModel.sectorsList.map { sector ->
                        val saved = savedScores.find { it.categoryName.equals(sector.title, true) }
                        if (saved != null) sector.copy(score = saved.score) else sector
                    }
                    viewModel.sectorsList = updatedSectors
                    binding.wheelView.sectors = updatedSectors.toMutableList()
                    binding.wheelView.invalidate()
                    updateUi(binding.wheelView.currentActiveIndex)
                }
            }
        }
    }

    private fun saveSectorsToDb(sectors: List<com.example.lifeharmonyapp.Sector>) {
        lifecycleScope.launch(Dispatchers.IO) {
            val db = AppDatabase.getDatabase(requireContext())
            val scoreEntities = sectors.map { sector ->
                WheelScore(categoryName = sector.title.uppercase(), score = sector.score)
            }
            db.wheelDao().saveScores(scoreEntities)
        }
    }

    private fun updateUi(index: Int) {
        val allSectors = binding.wheelView.sectors
        if (allSectors.isEmpty() || index !in allSectors.indices) return
        val sector = allSectors[index]
        binding.tvSectorTitle.text = sector.title.uppercase()
        binding.tvSectorDesc.text = sector.description
        binding.tvBalancePercent.text = "${sector.score * 10}%"
        val averageScore = allSectors.sumOf { it.score }.toFloat() / allSectors.size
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
        val score = viewModel.sectorsList.find { it.title.equals(sectorName, true) }?.score ?: 5
        val bundle = Bundle().apply { putInt("score", score) }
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