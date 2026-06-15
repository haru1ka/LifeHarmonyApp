package com.example.lifeharmonyapp

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.lifeharmonyapp.data.BottomSheetChallenge
import com.example.lifeharmonyapp.databinding.FragmentHomeBinding
import com.example.lifeharmonyapp.databinding.ItemWishAddBinding
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.lifeharmonyapp.data.AppDatabase
import com.example.lifeharmonyapp.data.model.Wish
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var cellsMap: Map<Int, ItemWishAddBinding>
    private lateinit var cellsList: List<ItemWishAddBinding>
    private val viewModel: BalanceViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentHomeBinding.bind(view)
        super.onViewCreated(view, savedInstanceState)

        cellsMap = mapOf(
            R.id.cell_1_1 to binding.cell11,
            R.id.cell_1_2 to binding.cell12,
            R.id.cell_1_3 to binding.cell13,
            R.id.cell_2_1 to binding.cell21,
            R.id.cell_2_3 to binding.cell23,
            R.id.cell_3_1 to binding.cell31,
            R.id.cell_3_2 to binding.cell32,
            R.id.cell_3_3 to binding.cell33
        )

        cellsList = listOf(
            binding.cell11, binding.cell12, binding.cell13,
            binding.cell21, binding.cell23,
            binding.cell31, binding.cell32, binding.cell33
        )

        loadWishesFromDb()

        binding.gridContainer.post {
            if (_binding != null) {
                binding.gridContainer.layoutParams.height = binding.gridContainer.width
                binding.gridContainer.requestLayout()
            }
        }

        parentFragmentManager.setFragmentResultListener("new_wish", viewLifecycleOwner) { _, bundle ->
            val img = bundle.getInt("img")
            val txt = bundle.getString("txt") ?: ""
            val targetCellId = bundle.getInt("target_cell_id")
            val customUri = bundle.getString("custom_uri")

            val newWish = Wish(
                position = targetCellId,
                text = txt,
                sphere = "Сфера",
                imagePath = customUri ?: img.toString()
            )

            // ИСПРАВЛЕНО: теперь вызываем updateWish, который реально существует в DAO
            viewLifecycleOwner.lifecycleScope.launch {
                AppDatabase.getDatabase(requireContext()).wishDao().updateWish(newWish)
            }

            if (targetCellId == R.id.cell_center) {
                val firstEmptyCell = cellsList.find { it.layoutAddState.visibility == View.VISIBLE }
                firstEmptyCell?.let { updateCellUI(it, img, txt, bundle) }
            } else {
                cellsMap[targetCellId]?.let { updateCellUI(it, img, txt, bundle) }
            }
        }

        setupClickListeners()

        binding.cardWheel.setOnClickListener {
            val bottomNav = requireActivity().findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_navigation)
            bottomNav.selectedItemId = R.id.balanceFragment
        }
        binding.tvProfile.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_profileFragment)
        }
        binding.challange.setOnClickListener {
            BottomSheetChallenge().show(parentFragmentManager, "ChallengeBottomSheet")
        }
    }

    private fun loadWishesFromDb() {
        viewLifecycleOwner.lifecycleScope.launch {
            val allWishes = AppDatabase.getDatabase(requireContext()).wishDao().getAllWishes()
            allWishes.forEach { wish ->
                cellsMap[wish.position]?.let { binding ->
                    binding.layoutAddState.visibility = View.GONE
                    binding.tvWishTitle.text = wish.text
                    binding.tvWishTitle.visibility = View.VISIBLE
                    binding.ivWishPhoto.visibility = View.VISIBLE

                    if (wish.imagePath.startsWith("content://")) {
                        binding.ivWishPhoto.setImageURI(android.net.Uri.parse(wish.imagePath))
                    } else {
                        wish.imagePath.toIntOrNull()?.let {
                            binding.ivWishPhoto.setImageResource(it)
                        }
                    }
                }
            }
        }
    }

    private fun updateCellUI(cell: ItemWishAddBinding, img: Int, txt: String, bundle: Bundle) {
        val customUri = bundle.getString("custom_uri")
        cell.layoutAddState.visibility = View.GONE
        cell.tvWishTitle.text = txt
        cell.tvWishTitle.visibility = View.VISIBLE
        cell.ivWishPhoto.visibility = View.VISIBLE

        if (!customUri.isNullOrEmpty()) {
            cell.ivWishPhoto.setImageURI(android.net.Uri.parse(customUri))
        } else {
            cell.ivWishPhoto.setImageResource(img)
        }
    }

    private fun setupClickListeners() {
        binding.cellCenter.setOnClickListener { openBottomSheet(R.id.cell_center) }
        cellsMap.forEach { (id, cellBinding) ->
            cellBinding.root.setOnClickListener { openBottomSheet(id) }
        }
    }

    private fun openBottomSheet(cellId: Int) {
        val currentSectors = viewModel.sectorsList
        val bottomSheet = BottomSheetAddWish(sectors = currentSectors, targetCellId = cellId)
        bottomSheet.arguments = Bundle().apply { putInt("cell_id", cellId) }
        bottomSheet.show(parentFragmentManager, "BottomSheetAddWish")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}