package com.example.wellnesspulse.services

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log

class HydrationReminderService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("HydrationReminder", "Service started")

        try {
            val notificationHelper = NotificationHelper(this)
            notificationHelper.showHydrationReminder()

            // Reschedule the next reminder if it's an interval reminder
            val sharedPreferencesHelper = com.example.wellnesspulse.utils.SharedPreferencesHelper(this)
            if (sharedPreferencesHelper.areRemindersEnabled()) {
                val reminderScheduler = com.example.wellnesspulse.utils.HydrationReminderScheduler(this)
                reminderScheduler.scheduleReminders()
            }
        } catch (e: Exception) {
            Log.e("HydrationReminder", "Error showing notification: ${e.message}")
        }

        stopSelf()
        return START_NOT_STICKY
    }
}