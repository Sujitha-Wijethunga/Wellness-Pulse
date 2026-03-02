package com.example.wellnesspulse.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wellnesspulse.R
import com.example.wellnesspulse.adapters.HabitsAdapter
import com.example.wellnesspulse.databinding.FragmentHabitsBinding
import com.example.wellnesspulse.models.Habit
import com.example.wellnesspulse.utils.SharedPreferencesHelper
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class HabitsFragment : Fragment() {

    private var _binding: FragmentHabitsBinding? = null
    private val binding get() = _binding!!
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    private lateinit var habitsAdapter: HabitsAdapter
    private val habits = mutableListOf<Habit>()
    private var isEditMode = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHabitsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPreferencesHelper = SharedPreferencesHelper(requireContext())
        setupRecyclerView()
        loadHabits()
        setupClickListeners()
        updateProgress()
    }

    private fun setupRecyclerView() {
        habitsAdapter = HabitsAdapter(habits, { habit, action ->
            when (action) {
                "complete" -> markHabitComplete(habit)
                "edit" -> editHabit(habit)
                "delete" -> deleteHabit(habit)
                "toggle_edit" -> toggleEditModeForItem(habit)
            }
        }, isEditMode)

        binding.rvHabits.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = habitsAdapter
        }
    }

    private fun setupClickListeners() {
        binding.btnAddHabit.setOnClickListener {
            showAddHabitDialog()
        }

        binding.btnEditHabits.setOnClickListener {
            toggleEditMode()
        }
    }

    private fun toggleEditMode() {
        isEditMode = !isEditMode
        habitsAdapter.setEditMode(isEditMode)

        if (isEditMode) {
            binding.btnEditHabits.text = "Done Editing"
            binding.btnEditHabits.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_done, 0, 0, 0)
            Toast.makeText(requireContext(), "Edit mode enabled. Tap on habits to edit or delete.", Toast.LENGTH_SHORT).show()
        } else {
            binding.btnEditHabits.text = "Edit Habits"
            binding.btnEditHabits.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_edit, 0, 0, 0)
        }
    }

    private fun toggleEditModeForItem(habit: Habit) {
        if (!isEditMode) {
            toggleEditMode()
        }
    }

    private fun editHabit(habit: Habit) {
        showEditHabitDialog(habit)
    }

    private fun showEditHabitDialog(habit: Habit) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_habit, null)
        val etHabitName = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.et_habit_name)
        val etHabitDescription = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.et_habit_description)
        val etDailyTarget = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.et_daily_target)

        // Pre-fill with current values
        etHabitName.setText(habit.title)
        etHabitDescription.setText(habit.description)
        etDailyTarget.setText(habit.dailyTarget.toString())

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Edit Habit")
            .setView(dialogView)
            .setPositiveButton("Update") { dialog, _ ->
                val name = etHabitName.text.toString().trim()
                val description = etHabitDescription.text.toString().trim()
                val target = etDailyTarget.text.toString().toIntOrNull() ?: 1

                if (name.isNotEmpty()) {
                    updateHabit(habit, name, description, target)
                } else {
                    Toast.makeText(requireContext(), "Please enter habit name", Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .create()

        dialog.show()
    }

    private fun updateHabit(oldHabit: Habit, name: String, description: String, target: Int) {
        val updatedHabit = oldHabit.copy(
            title = name,
            description = description,
            dailyTarget = target
        )

        val index = habits.indexOfFirst { it.id == oldHabit.id }
        if (index != -1) {
            habits[index] = updatedHabit
            sharedPreferencesHelper.saveHabits(habits)
            habitsAdapter.notifyItemChanged(index)
            Toast.makeText(requireContext(), "Habit updated successfully!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadHabits() {
        habits.clear()
        habits.addAll(sharedPreferencesHelper.getHabits())
        habitsAdapter.notifyDataSetChanged()
        updateEmptyState()
        updateHabitsCount()
    }

    private fun showAddHabitDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_habit, null)
        val etHabitName = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.et_habit_name)
        val etHabitDescription = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.et_habit_description)
        val etDailyTarget = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.et_daily_target)

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Add Habit")
            .setView(dialogView)
            .setPositiveButton("Save") { dialog, _ ->
                val name = etHabitName.text.toString().trim()
                val description = etHabitDescription.text.toString().trim()
                val target = etDailyTarget.text.toString().toIntOrNull() ?: 1

                if (name.isNotEmpty()) {
                    addHabit(name, description, target)
                } else {
                    Toast.makeText(requireContext(), "Please enter habit name", Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .create()

        dialog.show()
    }

    private fun addHabit(name: String, description: String, target: Int) {
        val newHabit = Habit(
            title = name,
            description = description,
            dailyTarget = target,
            unit = "times"
        )

        habits.add(newHabit)
        sharedPreferencesHelper.saveHabits(habits)
        habitsAdapter.notifyDataSetChanged()
        updateProgress()
        updateEmptyState()
        updateHabitsCount()

        Toast.makeText(requireContext(), "Habit added successfully!", Toast.LENGTH_SHORT).show()
    }

    private fun markHabitComplete(habit: Habit) {
        val updatedHabit = habit.copy(
            currentCount = habit.currentCount + 1,
            isCompleted = (habit.currentCount + 1) >= habit.dailyTarget
        )

        val index = habits.indexOfFirst { it.id == habit.id }
        if (index != -1) {
            habits[index] = updatedHabit
            sharedPreferencesHelper.saveHabits(habits)
            habitsAdapter.notifyItemChanged(index)
            updateProgress()
        }
    }

    private fun deleteHabit(habit: Habit) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Habit")
            .setMessage("Are you sure you want to delete \"${habit.title}\"?")
            .setPositiveButton("Delete") { dialog, _ ->
                habits.removeAll { it.id == habit.id }
                sharedPreferencesHelper.saveHabits(habits)
                habitsAdapter.notifyDataSetChanged()
                updateProgress()
                updateEmptyState()
                updateHabitsCount()
                Toast.makeText(requireContext(), "Habit deleted", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun updateProgress() {
        val totalHabits = habits.size
        val completedHabits = habits.count { it.isCompleted }
        val percentage = if (totalHabits > 0) {
            (completedHabits.toFloat() / totalHabits.toFloat() * 100).toInt()
        } else {
            0
        }

        binding.tvProgressText.text = "$completedHabits of $totalHabits habits completed ($percentage%)"
    }

    private fun updateHabitsCount() {
        val count = habits.size
        binding.tvHabitsCount.text = "$count ${if (count == 1) "habit" else "habits"}"
    }

    private fun updateEmptyState() {
        if (habits.isEmpty()) {
            binding.emptyState.visibility = View.VISIBLE
            binding.rvHabits.visibility = View.GONE
            binding.tvHabitsCount.visibility = View.GONE
            binding.btnEditHabits.visibility = View.GONE
        } else {
            binding.emptyState.visibility = View.GONE
            binding.rvHabits.visibility = View.VISIBLE
            binding.tvHabitsCount.visibility = View.VISIBLE
            binding.btnEditHabits.visibility = View.VISIBLE
        }
    }

    override fun onResume() {
        super.onResume()
        loadHabits()
        updateProgress()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}