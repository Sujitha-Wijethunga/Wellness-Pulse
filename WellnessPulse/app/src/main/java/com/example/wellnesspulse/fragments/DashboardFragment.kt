package com.example.wellnesspulse.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.wellnesspulse.R
import com.example.wellnesspulse.databinding.FragmentDashboardBinding
import com.example.wellnesspulse.utils.SharedPreferencesHelper
import com.example.wellnesspulse.chart.MoodChartHelper

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    private lateinit var moodChartHelper: MoodChartHelper

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPreferencesHelper = SharedPreferencesHelper(requireContext())
        moodChartHelper = MoodChartHelper()

        updateProgress()
        setupMoodChart()
        setupHydrationProgress()
        setupClickListeners()
    }

    private fun updateProgress() {
        val habits = sharedPreferencesHelper.getHabits()
        val totalHabits = habits.size
        val completedHabits = habits.count { it.isCompleted }
        val percentage = if (totalHabits > 0) {
            (completedHabits.toFloat() / totalHabits.toFloat() * 100).toInt()
        } else {
            0
        }

        binding.progressDaily.progress = percentage
        binding.tvProgressText.text = "$completedHabits/$totalHabits completed ($percentage%)"
    }

    private fun setupHydrationProgress() {
        val hydrationEntries = sharedPreferencesHelper.getHydrationEntries()
        val dailyGoal = sharedPreferencesHelper.getDailyHydrationGoal()
        val todayEntries = hydrationEntries.filter { it.isToday() }
        val totalIntake = todayEntries.sumOf { it.amount }
        val progress = if (dailyGoal > 0) {
            (totalIntake.toFloat() / dailyGoal.toFloat() * 100).coerceAtMost(100f)
        } else {
            0f
        }

        binding.progressHydration.progress = progress.toInt()
        binding.tvHydrationProgress.text = "${String.format("%.0f", progress)}%"
        binding.tvWaterAmount.text = "${totalIntake}ml"
    }

    private fun setupMoodChart() {
        val moodEntries = sharedPreferencesHelper.getMoodEntries()
        moodChartHelper.setupMoodChart(binding.chartMoodTrend, moodEntries)
    }

    private fun setupClickListeners() {
        binding.cardHabits.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, HabitsFragment())
                .addToBackStack(null)
                .commit()
        }

        binding.cardHydration.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, HydrationFragment())
                .addToBackStack(null)
                .commit()
        }

        binding.cardMood.setOnClickListener {
            showMoodDialog()
        }
    }

    private fun showMoodDialog() {
        val moods = listOf(
            "😠 Angry" to "😠",
            "😔 Sad" to "😔",
            "😐 Neutral" to "😐",
            "😊 Happy" to "😊",
            "🤩 Excited" to "🤩"
        )

        val moodTitles = moods.map { it.first }.toTypedArray()

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("How are you feeling today?")
            .setItems(moodTitles) { dialog, which ->
                val selectedMood = moods[which]
                val moodText = selectedMood.first.substring(2).trim()
                saveMoodEntry(selectedMood.second, moodText)
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun saveMoodEntry(emoji: String, moodText: String) {
        val newEntry = com.example.wellnesspulse.models.MoodEntry(
            moodEmoji = emoji,
            moodText = moodText,
            timestamp = System.currentTimeMillis()
        )
        val currentEntries = sharedPreferencesHelper.getMoodEntries().toMutableList()
        currentEntries.add(newEntry)
        sharedPreferencesHelper.saveMoodEntries(currentEntries)
        setupMoodChart()

        Toast.makeText(requireContext(), "Mood logged: $moodText $emoji", Toast.LENGTH_SHORT).show()
    }

    override fun onResume() {
        super.onResume()
        updateProgress()
        setupHydrationProgress()
        setupMoodChart()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}