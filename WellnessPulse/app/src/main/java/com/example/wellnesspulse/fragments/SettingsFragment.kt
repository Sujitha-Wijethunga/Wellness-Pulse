package com.example.wellnesspulse.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.wellnesspulse.AuthActivity
import com.example.wellnesspulse.R
import com.example.wellnesspulse.databinding.FragmentSettingsBinding
import com.example.wellnesspulse.utils.SharedPreferencesHelper
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPreferencesHelper = SharedPreferencesHelper(requireContext())
        setupClickListeners()
        loadUserInfo()
        loadSettings()
    }

    private fun loadUserInfo() {
        val userName = sharedPreferencesHelper.getUserName()
        val userEmail = sharedPreferencesHelper.getUserEmail()

        binding.tvUserName.text = if (userName.isNotEmpty()) userName else "User"
        binding.tvUserEmail.text = if (userEmail.isNotEmpty()) userEmail else "user@example.com"
    }

    private fun loadSettings() {
        // Load notification settings
        binding.switchNotifications.isChecked = sharedPreferencesHelper.areNotificationsEnabled()

        // Load reminder settings
        binding.switchReminders.isChecked = sharedPreferencesHelper.areRemindersEnabled()
    }

    private fun setupClickListeners() {
        // Logout
        binding.btnLogout.setOnClickListener {
            showLogoutConfirmation()
        }

        // Notifications
        binding.switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            sharedPreferencesHelper.setNotificationsEnabled(isChecked)
            Toast.makeText(requireContext(),
                if (isChecked) "Notifications enabled" else "Notifications disabled",
                Toast.LENGTH_SHORT).show()
        }

        // Hydration Reminders
        binding.switchReminders.setOnCheckedChangeListener { _, isChecked ->
            sharedPreferencesHelper.setRemindersEnabled(isChecked)
            Toast.makeText(requireContext(),
                if (isChecked) "Hydration reminders enabled" else "Hydration reminders disabled",
                Toast.LENGTH_SHORT).show()
        }

        // Reset Data
        binding.btnResetData.setOnClickListener {
            showResetDataConfirmation()
        }

        // App Info
        binding.cardAppInfo.setOnClickListener {
            showAppInfoDialog()
        }

        // Privacy Policy
        binding.cardPrivacy.setOnClickListener {
            showPrivacyPolicyDialog()
        }

        // Terms of Service
        binding.cardTerms.setOnClickListener {
            showTermsDialog()
        }
    }

    private fun showLogoutConfirmation() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout") { dialog, _ ->
                performLogout()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun showResetDataConfirmation() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Reset All Data")
            .setMessage("This will delete all your habits, mood entries, and hydration data. This action cannot be undone.")
            .setPositiveButton("Reset") { dialog, _ ->
                sharedPreferencesHelper.clearAllData()
                Toast.makeText(requireContext(), "All data has been reset", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun showAppInfoDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("App Information")
            .setMessage("WellnessPulse v1.0\n\nA comprehensive wellness tracking app to help you build healthy habits, stay hydrated, and monitor your mood.")
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun showPrivacyPolicyDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Privacy Policy")
            .setMessage("Your privacy is important to us. All your data is stored locally on your device and is not shared with any third parties.")
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun showTermsDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Terms of Service")
            .setMessage("By using WellnessPulse, you agree to use the app for personal wellness tracking purposes only.")
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun performLogout() {
        sharedPreferencesHelper.clearAllDataIncludingUser()
        val intent = Intent(requireContext(), AuthActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}