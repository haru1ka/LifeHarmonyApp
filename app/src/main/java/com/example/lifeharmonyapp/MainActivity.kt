package com.example.lifeharmonyapp

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.lifeharmonyapp.databinding.ActivityMainBinding
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        //setContentView(R.layout.fragment_verification)
        /*ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets

         */
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)

        bottomNav.setupWithNavController(navController)

        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.homeFragment,
                R.id.myDayFragment,
                R.id.balanceFragment,
                R.id.RelationshipsFragment,
                R.id.HealthFragment,
                R.id.CareerFragment,
                R.id.BrightnessLifeFragment,
                R.id.spiritualityFragment,
                R.id.PersonalGrowthFragment -> {
                    bottomNav.visibility = View.VISIBLE
                }

                else -> {
                    bottomNav.visibility = View.GONE
                }
            }

            when (destination.id) {
                R.id.balanceFragment,
                R.id.RelationshipsFragment,
                R.id.HealthFragment,
                R.id.CareerFragment,
                R.id.BrightnessLifeFragment,
                R.id.spiritualityFragment,
                R.id.PersonalGrowthFragment -> {
                    if (bottomNav.selectedItemId != R.id.balanceFragment) {
                        bottomNav.menu.findItem(R.id.balanceFragment)?.isChecked = true
                    }
                }

                R.id.homeFragment -> {
                    if (bottomNav.selectedItemId != R.id.homeFragment) {
                        bottomNav.menu.findItem(R.id.homeFragment)?.isChecked = true
                    }
                }
                R.id.myDayFragment -> {
                    if (bottomNav.selectedItemId != R.id.myDayFragment) {
                        bottomNav.menu.findItem(R.id.myDayFragment)?.isChecked = true
                    }
                }
            }
        }
    }
}
