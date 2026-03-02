package com.example.wellnesspulse

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.wellnesspulse.adapters.OnboardingAdapter
import com.example.wellnesspulse.databinding.ActivityOnboardingBinding
import com.example.wellnesspulse.models.OnboardingItem
import com.example.wellnesspulse.utils.SharedPreferencesHelper

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding
    private lateinit var onboardingAdapter: OnboardingAdapter
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferencesHelper = SharedPreferencesHelper(this)
        setupOnboarding()
        setupClickListeners()
    }

    private fun setupOnboarding() {
        val onboardingItems = listOf(
            OnboardingItem(
                title = "Track your habits daily",
                description = "Stay consistent with routines like water, steps, and meditation.",
                imageRes = R.drawable.ic_habits
            ),
            OnboardingItem(
                title = "Log your moods easily",
                description = "Express how you feel with emoji-based journaling.",
                imageRes = R.drawable.ic_mood
            ),
            OnboardingItem(
                title = "Stay hydrated, stay healthy",
                description = "Smart reminders keep your water intake on track.",
                imageRes = R.drawable.ic_water
            )
        )

        onboardingAdapter = OnboardingAdapter(onboardingItems)
        binding.viewPager.adapter = onboardingAdapter

        // Add page change listener to update button text
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.btnNext.text = if (position == onboardingItems.size - 1) "Get Started" else "Next"
            }
        })
    }

    private fun setupClickListeners() {
        binding.btnNext.setOnClickListener {
            if (binding.viewPager.currentItem < onboardingAdapter.itemCount - 1) {
                binding.viewPager.currentItem = binding.viewPager.currentItem + 1
            } else {
                // Mark onboarding as completed and go to auth
                sharedPreferencesHelper.setOnboardingCompleted(true)

                startActivity(Intent(this, AuthActivity::class.java))
                finish()
            }
        }
    }
}