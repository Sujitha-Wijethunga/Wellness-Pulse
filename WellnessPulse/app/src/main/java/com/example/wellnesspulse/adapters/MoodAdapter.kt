package com.example.wellnesspulse.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.wellnesspulse.R
import com.example.wellnesspulse.models.MoodEntry
import com.google.android.material.card.MaterialCardView

class MoodAdapter(
    private val moodEntries: List<MoodEntry>,
    private val onShareClick: (MoodEntry) -> Unit,
    private val onDeleteClick: (MoodEntry) -> Unit
) : RecyclerView.Adapter<MoodAdapter.MoodViewHolder>() {

    inner class MoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvEmoji: TextView = itemView.findViewById(R.id.tv_mood_emoji)
        private val tvMoodText: TextView = itemView.findViewById(R.id.tv_mood_text)
        private val tvTimestamp: TextView = itemView.findViewById(R.id.tv_timestamp)
        private val btnShare: ImageView = itemView.findViewById(R.id.btn_share)
        private val btnDelete: ImageView = itemView.findViewById(R.id.btn_delete_mood)
        private val cardView: MaterialCardView = itemView.findViewById(R.id.card_mood)

        fun bind(entry: MoodEntry) {
            tvEmoji.text = entry.moodEmoji
            tvMoodText.text = entry.moodText
            tvTimestamp.text = entry.getFormattedDate()

            btnShare.setOnClickListener {
                onShareClick(entry)
            }

            btnDelete.setOnClickListener {
                onDeleteClick(entry)
            }

            // Set background color based on mood
            val backgroundColor = when (entry.moodEmoji) {
                "😠" -> R.color.mood_angry
                "😔" -> R.color.mood_sad
                "😐" -> R.color.mood_neutral
                "😊" -> R.color.mood_happy
                "🤩" -> R.color.mood_excited
                else -> R.color.light_background
            }

            cardView.setCardBackgroundColor(ContextCompat.getColor(itemView.context, backgroundColor))
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood, parent, false)
        return MoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        holder.bind(moodEntries[position])
    }

    override fun getItemCount(): Int = moodEntries.size
}