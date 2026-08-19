package com.aura.habittracker.notification

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.aura.habittracker.AuraApp
import com.aura.habittracker.R
import com.aura.habittracker.domain.usecase.ToggleHabitCompletionUseCase
import com.aura.habittracker.presentation.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@AndroidEntryPoint
class HabitNotificationReceiver : BroadcastReceiver() {

    @Inject
    lateinit var toggleHabitCompletionUseCase: ToggleHabitCompletionUseCase

    @Inject
    lateinit var alarmScheduler: AlarmScheduler

    companion object {
        const val ACTION_HABIT_REMINDER = "com.aura.habittracker.ACTION_HABIT_REMINDER"
        const val ACTION_HABIT_COMPLETE = "com.aura.habittracker.ACTION_HABIT_COMPLETE"
        const val EXTRA_HABIT_ID = "extra_habit_id"
        const val EXTRA_HABIT_TITLE = "extra_habit_title"
        const val EXTRA_HABIT_DESC = "extra_habit_desc"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val habitId = intent.getLongExtra(EXTRA_HABIT_ID, -1L)
        if (habitId == -1L) return

        when (intent.action) {
            ACTION_HABIT_REMINDER -> {
                val title = intent.getStringExtra(EXTRA_HABIT_TITLE) ?: "Habit Reminder"
                val desc = intent.getStringExtra(EXTRA_HABIT_DESC) ?: "Time to complete your habit!"
                showNotification(context, habitId, title, desc)
            }
            ACTION_HABIT_COMPLETE -> {
                // User pressed 'Complete' button directly on notification
                val notificationManager = NotificationManagerCompat.from(context)
                notificationManager.cancel(habitId.toInt())

                CoroutineScope(Dispatchers.IO).launch {
                    val today = LocalDate.now().format(DateTimeFormatter.ISO_DATE)
                    toggleHabitCompletionUseCase(habitId, today)
                }
            }
        }
    }

    private fun showNotification(context: Context, habitId: Long, title: String, desc: String) {
        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            habitId.toInt(),
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Complete action button
        val completeIntent = Intent(context, HabitNotificationReceiver::class.java).apply {
            action = ACTION_HABIT_COMPLETE
            putExtra(EXTRA_HABIT_ID, habitId)
        }
        val completePendingIntent = PendingIntent.getBroadcast(
            context,
            (habitId + 10000).toInt(),
            completeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, AuraApp.REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Time for: $title ✨")
            .setContentText(desc.ifEmpty { "Consistency creates mastery. Check in now!" })
            .setStyle(NotificationCompat.BigTextStyle().bigText(desc.ifEmpty { "Consistency creates mastery. Check in now!" }))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .addAction(R.drawable.ic_launcher_foreground, "Done ✔", completePendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(habitId.toInt(), notification)
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }
}
