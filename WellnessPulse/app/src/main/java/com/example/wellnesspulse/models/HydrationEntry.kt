package com.example.wellnesspulse.models

import java.text.SimpleDateFormat
import java.util.*

data class HydrationEntry(
    val id: String = System.currentTimeMillis().toString(),
    val amount: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun getFormattedTime(): String {
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        return timeFormat.format(Date(timestamp))
    }

    fun getFormattedDateTime(): String {
        val dateFormat = SimpleDateFormat("hh:mm a • MMM dd", Locale.getDefault())
        return dateFormat.format(Date(timestamp))
    }

    fun isToday(): Boolean {
        val calendar = Calendar.getInstance()
        val today = calendar.time

        calendar.time = Date(timestamp)
        val entryDate = calendar.time

        val dateFormat = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        return dateFormat.format(today) == dateFormat.format(entryDate)
    }
}