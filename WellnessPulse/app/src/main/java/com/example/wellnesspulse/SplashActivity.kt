package com.example.wellnesspulse

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.wellnesspulse.utils.SharedPreferencesHelper

class SplashActivity : AppCompatActivity() {

    private val SPLASH_DELAY: Long = 2000 // 2 seconds

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Hide action bar
        supportActionBar?.hide()

        // Delay for splash screen
        Handler(Looper.getMainLooper()).postDelayed({
            // Check if user has completed onboarding and is logged in
            val sharedPreferencesHelper = SharedPreferencesHelper(this)

            val intent = when {
                !sharedPreferencesHelper.isOnboardingCompleted() -> {
                    Intent(this, OnboardingActivity::class.java)
                }
                !sharedPreferencesHelper.isUserLoggedIn() -> {
                    Intent(this, AuthActivity::class.java)
                }
                else -> {
                    Intent(this, MainActivity::class.java)
                }
            }

            startActivity(intent)
            finish()
        }, SPLASH_DELAY)
    }
}