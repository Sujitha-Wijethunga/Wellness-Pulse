package com.example.wellnesspulse.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wellnesspulse.R
import com.example.wellnesspulse.adapters.MoodAdapter
import com.example.wellnesspulse.databinding.FragmentMoodJournalBinding
import com.example.wellnesspulse.models.MoodEntry
import com.example.wellnesspulse.utils.SharedPreferencesHelper

class MoodJournalFragment : Fragment() {

    private var _binding: FragmentMoodJournalBinding? = null
    private val binding get() = _binding!!
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    private lateinit var moodAdapter: MoodAdapter
    private val moodEntries = mutableListOf<MoodEntry>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoodJournalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPreferencesHelper = SharedPreferencesHelper(requireContext())
        setupRecyclerView()
        loadMoodEntries()
        setupClickListeners()
        setupMoodHistoryTabs()
    }

    private fun setupRecyclerView() {
        moodAdapter = MoodAdapter(moodEntries,
            onShareClick = { entry ->
                shareMoodEntry(entry)
            },
            onDeleteClick = { entry ->
                deleteMoodEntry(entry)
            }
        )
        binding.rvMoodEntries.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = moodAdapter
        }
    }

    private fun deleteMoodEntry(entry: MoodEntry) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Mood Entry")
            .setMessage("Are you sure you want to delete this mood entry?")
            .setPositiveButton("Delete") { dialog, _ ->
                val currentEntries = sharedPreferencesHelper.getMoodEntries().toMutableList()
                currentEntries.removeAll { it.timestamp == entry.timestamp }
                sharedPreferencesHelper.saveMoodEntries(currentEntries)
                loadMoodEntries()
                Toast.makeText(requireContext(), "Mood entry deleted", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun loadMoodEntries() {
        try {
            moodEntries.clear()
            val allEntries = sharedPreferencesHelper.getMoodEntries()
            moodEntries.addAll(allEntries.sortedByDescending { it.timestamp })
            moodAdapter.notifyDataSetChanged()

            updateEmptyState()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Error loading mood entries", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateEmptyState() {
        if (moodEntries.isEmpty()) {
            binding.emptyState.visibility = View.VISIBLE
            binding.rvMoodEntries.visibility = View.GONE
        } else {
            binding.emptyState.visibility = View.GONE
            binding.rvMoodEntries.visibility = View.VISIBLE
        }
    }

    private fun setupClickListeners() {
        binding.btnAddMood.setOnClickListener {
            showMoodSelectionDialog()
        }
    }

    private fun setupMoodHistoryTabs() {
        // Simplified - only show list view, removed calendar
        binding.tabList.setOnClickListener {
            setActiveTab(true)
        }
        setActiveTab(true)
    }

    private fun setActiveTab(isListTab: Boolean) {
        if (isListTab) {
            binding.tabList.setBackgroundResource(R.drawable.active_tab_background)
            binding.tabList.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.white))
        }
    }

    private fun showMoodSelectionDialog() {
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
                try {
                    val selectedMood = moods[which]
                    val moodText = selectedMood.first.substring(2).trim()
                    saveMoodEntry(selectedMood.second, moodText)
                    dialog.dismiss()
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(requireContext(), "Error saving mood", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun saveMoodEntry(emoji: String, moodText: String) {
        try {
            val newEntry = MoodEntry(
                moodEmoji = emoji,
                moodText = moodText,
                timestamp = System.currentTimeMillis()
            )

            val currentEntries = sharedPreferencesHelper.getMoodEntries().toMutableList()
            currentEntries.add(newEntry)
            sharedPreferencesHelper.saveMoodEntries(currentEntries)
            loadMoodEntries()

            Toast.makeText(requireContext(), "Mood logged: $moodText", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Error saving mood", Toast.LENGTH_SHORT).show()
        }
    }

    private fun shareMoodEntry(entry: MoodEntry) {
        try {
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT,
                    "I'm sharing my mood from WellnessPulse! 😊\n\n" +
                            "I was feeling ${entry.moodText} ${entry.moodEmoji} on ${entry.getFormattedDate()}\n\n" +
                            "Track your wellness with WellnessPulse!"
                )
            }
            startActivity(Intent.createChooser(shareIntent, "Share your mood"))
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error sharing mood", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        loadMoodEntries()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}