package com.example.wellnesspulse.models

import java.text.SimpleDateFormat
import java.util.*

data class MoodEntry(
    val moodEmoji: String = "",
    val moodText: String = "",
    val timestamp: Long = System.currentTimeMillis()
) {
    fun getFormattedDate(): String {
        val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
        return dateFormat.format(Date(timestamp))
    }
}