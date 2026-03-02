package com.example.wellnesspulse

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.wellnesspulse.databinding.ActivityMainBinding
import com.example.wellnesspulse.fragments.DashboardFragment
import com.example.wellnesspulse.fragments.HabitsFragment
import com.example.wellnesspulse.fragments.HydrationFragment
import com.example.wellnesspulse.fragments.MoodJournalFragment
import com.example.wellnesspulse.fragments.SettingsFragment
import com.example.wellnesspulse.utils.SharedPreferencesHelper

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sharedPreferencesHelper = SharedPreferencesHelper(this)

        // Check if user has completed onboarding and is logged in
        if (!sharedPreferencesHelper.isOnboardingCompleted()) {
            startActivity(Intent(this, OnboardingActivity::class.java))
            finish()
            return
        }

        if (!sharedPreferencesHelper.isUserLoggedIn()) {
            startActivity(Intent(this, AuthActivity::class.java))
            finish()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBottomNavigation()

        // Load default fragment
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, DashboardFragment())
                .commit()
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, DashboardFragment())
                        .commit()
                    true
                }
                R.id.nav_habits -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, HabitsFragment())
                        .commit()
                    true
                }
                R.id.nav_hydration -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, HydrationFragment())
                        .commit()
                    true
                }
                R.id.nav_mood -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, MoodJournalFragment())
                        .commit()
                    true
                }
                R.id.nav_settings -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, SettingsFragment())
                        .commit()
                    true
                }
                else -> false
            }
        }
    }
}