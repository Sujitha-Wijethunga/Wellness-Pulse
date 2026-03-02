package com.example.wellnesspulse.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.wellnesspulse.R
import com.example.wellnesspulse.models.Habit
import com.google.android.material.card.MaterialCardView

class HabitsAdapter(
    private val habits: List<Habit>,
    private val onHabitAction: (Habit, String) -> Unit,
    private var isEditMode: Boolean = false
) : RecyclerView.Adapter<HabitsAdapter.HabitViewHolder>() {

    private var editMode: Boolean = false

    fun setEditMode(editMode: Boolean) {
        this.editMode = editMode
        notifyDataSetChanged()
    }

    inner class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardView: MaterialCardView = itemView.findViewById(R.id.card_habit)
        private val tvTitle: TextView = itemView.findViewById(R.id.tv_habit_title)
        private val tvDescription: TextView = itemView.findViewById(R.id.tv_habit_description)
        private val tvTarget: TextView = itemView.findViewById(R.id.tv_habit_target)
        private val tvProgress: TextView = itemView.findViewById(R.id.tv_habit_progress)
        private val tvStreak: TextView = itemView.findViewById(R.id.tv_habit_streak)
        private val btnComplete: Button = itemView.findViewById(R.id.btn_complete)
        private val btnEdit: ImageView = itemView.findViewById(R.id.btn_edit)
        private val btnDelete: ImageView = itemView.findViewById(R.id.btn_delete)
        private val layoutActions: LinearLayout = itemView.findViewById(R.id.layout_actions)

        fun bind(habit: Habit) {
            tvTitle.text = habit.title
            tvDescription.text = habit.description
            tvTarget.text = "Target: ${habit.dailyTarget} ${habit.unit}"
            tvProgress.text = "Progress: ${habit.currentCount}/${habit.dailyTarget} ${habit.unit}"
            tvStreak.text = "Streak: ${habit.streak} days"

            // Show/hide action buttons based on edit mode
            if (editMode) {
                layoutActions.visibility = View.VISIBLE
                btnComplete.visibility = View.GONE
            } else {
                layoutActions.visibility = View.GONE
                btnComplete.visibility = View.VISIBLE
            }

            if (habit.isCompleted) {
                btnComplete.text = "Completed"
                btnComplete.isEnabled = false
                btnComplete.setBackgroundColor(ContextCompat.getColor(itemView.context, R.color.success_green))
            } else {
                btnComplete.text = "Mark Complete"
                btnComplete.isEnabled = true
                btnComplete.setBackgroundColor(ContextCompat.getColor(itemView.context, R.color.primary_color))
            }

            btnComplete.setOnClickListener {
                onHabitAction(habit, "complete")
            }

            btnEdit.setOnClickListener {
                onHabitAction(habit, "edit")
            }

            btnDelete.setOnClickListener {
                onHabitAction(habit, "delete")
            }

            // Long press to toggle edit mode for this item
            cardView.setOnLongClickListener {
                onHabitAction(habit, "toggle_edit")
                true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        holder.bind(habits[position])
    }

    override fun getItemCount(): Int = habits.size
}