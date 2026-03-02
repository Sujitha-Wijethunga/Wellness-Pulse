package com.example.wellnesspulse.fragments

import android.app.AlertDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wellnesspulse.R
import com.example.wellnesspulse.adapters.HydrationAdapter
import com.example.wellnesspulse.databinding.FragmentHydrationBinding
import com.example.wellnesspulse.models.HydrationEntry
import com.example.wellnesspulse.utils.SharedPreferencesHelper
import com.example.wellnesspulse.utils.HydrationReminderScheduler
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Calendar

class HydrationFragment : Fragment() {

    private var _binding: FragmentHydrationBinding? = null
    private val binding get() = _binding!!
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    private lateinit var hydrationAdapter: HydrationAdapter
    private lateinit var reminderScheduler: HydrationReminderScheduler
    private val hydrationEntries = mutableListOf<HydrationEntry>()
    private var dailyGoal: Int = 2000 // Default goal in ml

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHydrationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPreferencesHelper = SharedPreferencesHelper(requireContext())
        reminderScheduler = HydrationReminderScheduler(requireContext())
        setupRecyclerView()
        loadHydrationData()
        setupClickListeners()
        updateProgress()
        updateReminderStatus()
    }

    private fun setupRecyclerView() {
        hydrationAdapter = HydrationAdapter(hydrationEntries)
        binding.rvHydrationEntries.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = hydrationAdapter
        }
    }

    private fun loadHydrationData() {
        hydrationEntries.clear()

        // Get all entries and filter today's entries
        val allEntries = sharedPreferencesHelper.getHydrationEntries()
        val todayEntries = allEntries.filter { it.isToday() }
            .sortedByDescending { it.timestamp }

        hydrationEntries.addAll(todayEntries)
        hydrationAdapter.notifyDataSetChanged()
        updateEmptyState()
    }

    private fun setupClickListeners() {
        binding.btnAddWater.setOnClickListener {
            showAddWaterDialog()
        }

        binding.btnSetReminder.setOnClickListener {
            showReminderSettingsDialog()
        }
    }

    private fun showAddWaterDialog() {
        val amounts = arrayOf("100 ml", "200 ml", "250 ml", "500 ml", "1000 ml", "Custom")

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Add Water Intake")
            .setItems(amounts) { dialog, which ->
                val amount = when (which) {
                    0 -> 100
                    1 -> 200
                    2 -> 250
                    3 -> 500
                    4 -> 1000
                    5 -> {
                        showCustomAmountDialog()
                        return@setItems
                    }
                    else -> 250
                }
                addWaterIntake(amount)
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun showCustomAmountDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_custom_amount, null)
        val etCustomAmount = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.et_custom_amount)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Custom Amount")
            .setView(dialogView)
            .setPositiveButton("Add") { dialog, _ ->
                val amount = etCustomAmount.text.toString().toIntOrNull() ?: 0
                if (amount > 0) {
                    addWaterIntake(amount)
                } else {
                    Toast.makeText(requireContext(), "Please enter a valid amount", Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun showReminderSettingsDialog() {
        val reminderOptions = arrayOf("Every 1 hour", "Every 2 hours", "Every 3 hours", "Every 4 hours", "Custom time", "Disable reminders")
        val currentInterval = sharedPreferencesHelper.getReminderInterval()
        var selectedItem = when (currentInterval) {
            1 -> 0
            2 -> 1
            3 -> 2
            4 -> 3
            else -> 1 // Default to 2 hours
        }

        if (!sharedPreferencesHelper.areRemindersEnabled()) {
            selectedItem = 5 // Disable reminders option
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Set Hydration Reminder")
            .setSingleChoiceItems(reminderOptions, selectedItem) { dialog, which ->
                when (which) {
                    0 -> setReminder(1, true)
                    1 -> setReminder(2, true)
                    2 -> setReminder(3, true)
                    3 -> setReminder(4, true)
                    4 -> {
                        showCustomTimeDialog()
                        return@setSingleChoiceItems
                    }
                    5 -> {
                        disableReminders()
                        dialog.dismiss()
                        return@setSingleChoiceItems
                    }
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun showCustomTimeDialog() {
        val calendar = Calendar.getInstance()
        val timePicker = TimePickerDialog(
            requireContext(),
            { _, hourOfDay, minute ->
                val selectedTime = String.format("%02d:%02d", hourOfDay, minute)
                setCustomReminder(selectedTime, hourOfDay, minute)
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            false
        )
        timePicker.setTitle("Set Daily Reminder Time")
        timePicker.show()
    }

    private fun addWaterIntake(amount: Int) {
        val newEntry = HydrationEntry(amount = amount)

        // Add to the beginning of the list for recent first display
        hydrationEntries.add(0, newEntry)

        // Save all entries (including previous days)
        val allEntries = sharedPreferencesHelper.getHydrationEntries().toMutableList()
        allEntries.add(newEntry)
        sharedPreferencesHelper.saveHydrationEntries(allEntries)

        hydrationAdapter.notifyDataSetChanged()
        updateProgress()
        updateEmptyState()

        Toast.makeText(requireContext(), "Added $amount ml water", Toast.LENGTH_SHORT).show()
    }

    private fun setReminder(intervalHours: Int, enabled: Boolean = true) {
        sharedPreferencesHelper.setReminderInterval(intervalHours)
        sharedPreferencesHelper.setRemindersEnabled(enabled)
        reminderScheduler.scheduleReminders()

        Toast.makeText(requireContext(), "Reminder set for every $intervalHours hours", Toast.LENGTH_SHORT).show()
        updateReminderStatus()
    }

    private fun setCustomReminder(time: String, hour: Int, minute: Int) {
        sharedPreferencesHelper.setCustomReminderTime(time)
        sharedPreferencesHelper.setRemindersEnabled(true)
        reminderScheduler.scheduleDailyReminder(hour, minute)

        Toast.makeText(requireContext(), "Daily reminder set for $time", Toast.LENGTH_SHORT).show()
        updateReminderStatus()
    }

    private fun disableReminders() {
        sharedPreferencesHelper.setRemindersEnabled(false)
        reminderScheduler.cancelReminders()

        Toast.makeText(requireContext(), "Reminders disabled", Toast.LENGTH_SHORT).show()
        updateReminderStatus()
    }

    private fun updateProgress() {
        val totalIntake = hydrationEntries.sumOf { it.amount }
        val progress = if (dailyGoal > 0) {
            (totalIntake.toFloat() / dailyGoal.toFloat() * 100).coerceAtMost(100f)
        } else {
            0f
        }

        binding.progressHydration.progress = progress.toInt()
        binding.tvCurrentIntake.text = "$totalIntake ml"
        binding.tvProgressPercentage.text = "${String.format("%.0f", progress)}% of daily goal"

        // Update goal from shared preferences
        dailyGoal = sharedPreferencesHelper.getDailyHydrationGoal()
        binding.tvDailyGoal.text = "$dailyGoal ml"
    }

    private fun updateReminderStatus() {
        val remindersEnabled = sharedPreferencesHelper.areRemindersEnabled()
        if (remindersEnabled) {
            val interval = sharedPreferencesHelper.getReminderInterval()
            binding.tvReminderStatus.text = "Reminders: Every $interval hours"
            binding.tvReminderStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.success_green))
        } else {
            binding.tvReminderStatus.text = "Reminders: Off"
            binding.tvReminderStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.error_red))
        }
    }

    private fun updateEmptyState() {
        if (hydrationEntries.isEmpty()) {
            binding.emptyState.visibility = View.VISIBLE
            binding.rvHydrationEntries.visibility = View.GONE
        } else {
            binding.emptyState.visibility = View.GONE
            binding.rvHydrationEntries.visibility = View.VISIBLE
        }
    }

    override fun onResume() {
        super.onResume()
        loadHydrationData()
        dailyGoal = sharedPreferencesHelper.getDailyHydrationGoal()
        updateProgress()
        updateReminderStatus()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}