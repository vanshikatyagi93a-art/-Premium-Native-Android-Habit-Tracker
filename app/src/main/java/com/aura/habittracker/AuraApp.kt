package com.aura.habittracker

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.core.content.getSystemService
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class AuraApp : Application() {

    companion object {
        const val REMINDER_CHANNEL_ID = "habit_reminders_channel"
        const val DIGEST_CHANNEL_ID = "daily_digest_channel"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val reminderChannel = NotificationChannel(
                REMINDER_CHANNEL_ID,
                getString(R.string.reminder_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = getString(R.string.reminder_channel_description)
                enableVibration(true)
                setShowBadge(true)
            }

            val digestChannel = NotificationChannel(
                DIGEST_CHANNEL_ID,
                getString(R.string.daily_digest_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = getString(R.string.daily_digest_channel_description)
            }

            val notificationManager = getSystemService<NotificationManager>()
            notificationManager?.createNotificationChannels(listOf(reminderChannel, digestChannel))
        }
    }
}
