
package com.nadinee.adventcalendar.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.nadinee.adventcalendar.data.AdventPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val preferences = AdventPreferences(appContext)

                val settings = preferences.settingsFlow.first()
                val visitStats = preferences.visitStatsFlow.first()

                if (settings.reminderEnabled) {
                    NotificationHelper.createNotificationChannel(appContext)
                    NotificationHelper.showReminder(
                        context = appContext,
                        streakDays = visitStats.streakDays,
                        lastVisitDate = visitStats.lastVisitDate
                    )

                    // Планируем следующее ежедневное напоминание.
                    ReminderScheduler.schedule(
                        context = appContext,
                        hour = settings.reminderHour,
                        minute = settings.reminderMinute
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
