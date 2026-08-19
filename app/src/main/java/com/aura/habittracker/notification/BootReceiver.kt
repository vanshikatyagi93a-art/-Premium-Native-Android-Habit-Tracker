package com.aura.habittracker.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.aura.habittracker.domain.repository.HabitRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject
    lateinit var habitRepository: HabitRepository

    @Inject
    lateinit var alarmScheduler: AlarmScheduler

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == "android.intent.action.QUICKBOOT_POWERON") {
            CoroutineScope(Dispatchers.IO).launch {
                val habits = habitRepository.getAllHabits().first()
                habits.filter { it.reminderEnabled && !it.isArchived }.forEach { habit ->
                    alarmScheduler.scheduleHabitReminder(habit)
                }
            }
        }
    }
}
