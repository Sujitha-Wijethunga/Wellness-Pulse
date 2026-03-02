package com.example.wellnesspulse.models

data class Habit(
    val id: String = System.currentTimeMillis().toString(),
    val title: String = "",
    val description: String = "",
    val dailyTarget: Int = 1,
    val unit: String = "times",
    val currentCount: Int = 0,
    val isCompleted: Boolean = false,
    val streak: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun getCompletionPercentage(): Float {
        return if (dailyTarget > 0) {
            (currentCount.toFloat() / dailyTarget.toFloat()) * 100
        } else {
            0f
        }
    }
}