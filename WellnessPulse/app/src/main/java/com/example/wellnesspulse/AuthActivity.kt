package com.example.wellnesspulse

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.wellnesspulse.databinding.ActivityAuthBinding
import com.example.wellnesspulse.utils.SharedPreferencesHelper

class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    private var isSignInMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferencesHelper = SharedPreferencesHelper(this)
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnCreateAccount.setOnClickListener {
            if (validateInputs()) {
                // Mark user as logged in
                sharedPreferencesHelper.setUserLoggedIn(true)

                // Store user data if needed
                val email = binding.etEmail.text.toString().trim()
                val fullName = if (isSignInMode) "User" else binding.etFullName.text.toString().trim()
                sharedPreferencesHelper.setUserEmail(email)
                sharedPreferencesHelper.setUserName(fullName)

                // Navigate to MainActivity
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
        }

        binding.tvSignIn.setOnClickListener {
            toggleAuthMode()
        }
    }

    private fun toggleAuthMode() {
        isSignInMode = !isSignInMode

        if (isSignInMode) {
            // Switch to sign in mode
            binding.tvTitle.text = "Welcome back! Sign in to continue"
            binding.btnCreateAccount.text = "Sign In"
            binding.tvSwitchAuth.text = "Don't have an account?"
            binding.tvSignIn.text = "Sign Up"

            // Hide full name and confirm password fields
            binding.tilFullName.visibility = View.GONE
            binding.tilConfirmPassword.visibility = View.GONE
        } else {
            // Switch to sign up mode
            binding.tvTitle.text = "Create an account to get started"
            binding.btnCreateAccount.text = "Create Account"
            binding.tvSwitchAuth.text = "Already have an account?"
            binding.tvSignIn.text = "Sign In"

            // Show full name and confirm password fields
            binding.tilFullName.visibility = View.VISIBLE
            binding.tilConfirmPassword.visibility = View.VISIBLE
        }
    }

    private fun validateInputs(): Boolean {
        val fullName = binding.etFullName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val confirmPassword = binding.etConfirmPassword.text.toString()

        if (!isSignInMode && fullName.isEmpty()) {
            Toast.makeText(this, "Please enter full name", Toast.LENGTH_SHORT).show()
            return false
        }

        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Please enter valid email", Toast.LENGTH_SHORT).show()
            return false
        }

        if (password.length < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
            return false
        }

        if (!isSignInMode && password != confirmPassword) {
            Toast.makeText(this, "Passwords don't match", Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }
}