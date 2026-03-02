package com.example.wellnesspulse.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.wellnesspulse.models.Habit
import com.example.wellnesspulse.models.MoodEntry
import com.example.wellnesspulse.models.HydrationEntry
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class SharedPreferencesHelper(context: Context) {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("WellnessPulsePrefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    // Onboarding Methods
    fun setOnboardingCompleted(completed: Boolean) {
        sharedPreferences.edit().putBoolean("onboarding_completed", completed).apply()
    }

    fun isOnboardingCompleted(): Boolean {
        return sharedPreferences.getBoolean("onboarding_completed", false)
    }

    // User Management Methods
    fun setUserLoggedIn(loggedIn: Boolean) {
        sharedPreferences.edit().putBoolean("user_logged_in", loggedIn).apply()
    }

    fun isUserLoggedIn(): Boolean {
        return sharedPreferences.getBoolean("user_logged_in", false)
    }

    fun setUserEmail(email: String) {
        sharedPreferences.edit().putString("user_email", email).apply()
    }

    fun getUserEmail(): String {
        return sharedPreferences.getString("user_email", "") ?: ""
    }

    fun setUserName(name: String) {
        sharedPreferences.edit().putString("user_name", name).apply()
    }

    fun getUserName(): String {
        return sharedPreferences.getString("user_name", "") ?: ""
    }

    fun logoutUser() {
        sharedPreferences.edit().remove("user_logged_in").apply()
    }

    // Habit Methods
    fun saveHabits(habits: List<Habit>) {
        val json = gson.toJson(habits)
        sharedPreferences.edit().putString("habits", json).apply()
    }

    fun getHabits(): List<Habit> {
        val json = sharedPreferences.getString("habits", null)
        return if (json != null) {
            val type = object : TypeToken<List<Habit>>() {}.type
            gson.fromJson<List<Habit>>(json, type) ?: emptyList()
        } else {
            emptyList()
        }
    }

    // Mood Entry Methods
    fun saveMoodEntries(moodEntries: List<MoodEntry>) {
        val json = gson.toJson(moodEntries)
        sharedPreferences.edit().putString("mood_entries", json).apply()
    }

    fun getMoodEntries(): List<MoodEntry> {
        val json = sharedPreferences.getString("mood_entries", null)
        return if (json != null) {
            val type = object : TypeToken<List<MoodEntry>>() {}.type
            gson.fromJson<List<MoodEntry>>(json, type) ?: emptyList()
        } else {
            emptyList()
        }
    }

    // Hydration Methods
    fun saveHydrationEntries(hydrationEntries: List<HydrationEntry>) {
        val json = gson.toJson(hydrationEntries)
        sharedPreferences.edit().putString("hydration_entries", json).apply()
    }

    fun getHydrationEntries(): List<HydrationEntry> {
        val json = sharedPreferences.getString("hydration_entries", null)
        return if (json != null) {
            val type = object : TypeToken<List<HydrationEntry>>() {}.type
            gson.fromJson<List<HydrationEntry>>(json, type) ?: emptyList()
        } else {
            emptyList()
        }
    }

    fun setDailyHydrationGoal(goal: Int) {
        sharedPreferences.edit().putInt("daily_hydration_goal", goal).apply()
    }

    fun getDailyHydrationGoal(): Int {
        return sharedPreferences.getInt("daily_hydration_goal", 2000)
    }

    // Hydration Reminder Methods
    fun setReminderInterval(intervalHours: Int) {
        sharedPreferences.edit().putInt("reminder_interval", intervalHours).apply()
    }

    fun getReminderInterval(): Int {
        return sharedPreferences.getInt("reminder_interval", 2) // Default: 2 hours
    }

    fun setCustomReminderTime(time: String) {
        sharedPreferences.edit().putString("custom_reminder_time", time).apply()
    }

    fun getCustomReminderTime(): String {
        return sharedPreferences.getString("custom_reminder_time", "09:00") ?: "09:00"
    }

    fun setRemindersEnabled(enabled: Boolean) {
        sharedPreferences.edit().putBoolean("hydration_reminders_enabled", enabled).apply()
    }

    fun areRemindersEnabled(): Boolean {
        return sharedPreferences.getBoolean("hydration_reminders_enabled", true)
    }

    // Notification Settings
    fun setNotificationsEnabled(enabled: Boolean) {
        sharedPreferences.edit().putBoolean("notifications_enabled", enabled).apply()
    }

    fun areNotificationsEnabled(): Boolean {
        return sharedPreferences.getBoolean("notifications_enabled", true)
    }

    // Data Management
    fun clearAllData() {
        // Clear all data except onboarding and user info
        val editor = sharedPreferences.edit()
        editor.remove("habits")
        editor.remove("mood_entries")
        editor.remove("hydration_entries")
        editor.remove("daily_hydration_goal")
        editor.remove("reminder_interval")
        editor.remove("custom_reminder_time")
        editor.remove("hydration_reminders_enabled")
        editor.remove("notifications_enabled")
        editor.apply()
    }

    // Complete reset including user data (for logout)
    fun clearAllDataIncludingUser() {
        sharedPreferences.edit().clear().apply()
    }
}