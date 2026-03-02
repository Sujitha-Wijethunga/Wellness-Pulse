package com.example.wellnesspulse.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.wellnesspulse.R
import com.example.wellnesspulse.models.HydrationEntry
import com.google.android.material.card.MaterialCardView

class HydrationAdapter(
    private val hydrationEntries: List<HydrationEntry>
) : RecyclerView.Adapter<HydrationAdapter.HydrationViewHolder>() {

    inner class HydrationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardView: MaterialCardView = itemView.findViewById(R.id.card_hydration_entry)
        private val tvAmount: TextView = itemView.findViewById(R.id.tv_amount)
        private val tvTime: TextView = itemView.findViewById(R.id.tv_time)

        fun bind(entry: HydrationEntry) {
            tvAmount.text = "${entry.amount} ml"
            tvTime.text = entry.getFormattedDateTime()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HydrationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_hydration_entry, parent, false)
        return HydrationViewHolder(view)
    }

    override fun onBindViewHolder(holder: HydrationViewHolder, position: Int) {
        holder.bind(hydrationEntries[position])
    }

    override fun getItemCount(): Int = hydrationEntries.size
}