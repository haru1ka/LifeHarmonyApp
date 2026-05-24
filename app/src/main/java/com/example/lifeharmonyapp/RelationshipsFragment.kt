package com.example.lifeharmonyapp.ui.relationships

import android.graphics.Color
import android.graphics.PorterDuff
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.RotateAnimation
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.lifeharmonyapp.R
import com.example.lifeharmonyapp.databinding.FragmentRelationshipsBinding

class RelationshipsFragment : Fragment() {

    private var _binding: FragmentRelationshipsBinding? = null
    private val binding get() = _binding!!

    private lateinit var progressIcons: List<View>

    private val filledColor = Color.parseColor("#67370C")
    private val emptyColor = Color.parseColor("#E5D8C5")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRelationshipsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initializeProgressIcons()
        setupClickListeners()
        setupBottomNavigation()

        updateProgressIcons(5)
    }

    private fun initializeProgressIcons() {
        progressIcons = listOf(
            binding.ivIcon1, binding.ivIcon2, binding.ivIcon3, binding.ivIcon4, binding.ivIcon5,
            binding.ivIcon6, binding.ivIcon7, binding.ivIcon8, binding.ivIcon9, binding.ivIcon10
        )
    }

    private fun updateProgressIcons(filledCount: Int) {
        progressIcons.forEachIndexed { index, imageView ->
            val color = if (index < filledCount) filledColor else emptyColor
            imageView.setBackgroundColor(Color.TRANSPARENT) // сброс
            (imageView as? ImageView)?.setColorFilter(color, PorterDuff.Mode.SRC_IN)
        }
    }

    private fun setupClickListeners() {
        binding.btnClose.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        var isExpanded = false
        binding.cardMyGoals.setOnClickListener {
            isExpanded = !isExpanded
            val animation = RotateAnimation(
                if (isExpanded) 0f else 180f,
                if (isExpanded) 180f else 0f,
                RotateAnimation.RELATIVE_TO_SELF, 0.5f,
                RotateAnimation.RELATIVE_TO_SELF, 0.5f
            ).apply {
                duration = 200
                fillAfter = true
            }
            binding.ivDropdownArrow.startAnimation(animation)
        }

        binding.cardCourses.setOnClickListener {
            showToast("Открыть курсы")
        }

        binding.cardMeditations.setOnClickListener {
            showToast("Открыть медитации")
        }

        binding.cardMedia.setOnClickListener {
            showToast("Открыть медиа")
        }

        binding.pbCircleProgress.progress = 5 // пример
        updateProgressIcons(binding.pbCircleProgress.progress)
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.selectedItemId = R.id.balanceFragment

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.homeFragment -> {
                    navigateToFragment(R.id.homeFragment)
                    true
                }
                R.id.homeFragment -> {
                    navigateToFragment(R.id.homeFragment)
                    true
                }
                R.id.balanceFragment -> {
                    true
                }
                R.id.homeFragment -> {
                    navigateToFragment(R.id.homeFragment)
                    true
                }
                R.id.homeFragment -> {
                    navigateToFragment(R.id.homeFragment)
                    true
                }
                else -> false
            }
        }
    }

    private fun navigateToFragment(destinationId: Int) {
        when (destinationId) {
            R.id.homeFragment -> showToast("Переход: Главная")
            R.id.homeFragment -> showToast("Переход: Мой день")
            R.id.homeFragment -> showToast("Переход: Сообщество")
            R.id.homeFragment -> showToast("Переход: Библиотека")
        }
    }
    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}