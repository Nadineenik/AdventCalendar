package com.nadinee.adventcalendar.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.nadinee.adventcalendar.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import android.graphics.BitmapFactory

object NotificationHelper {
    private const val CHANNEL_ID = "advent_reminders"
    private const val NOTIFICATION_ID = 1001
    private const val REQUEST_CODE = 1001

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            "Рождественские напоминания",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Ежедневные напоминания открыть адвент-календарь"
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 250, 150, 250)
            enableLights(true)
            lightColor = Color.rgb(212, 175, 55)
        }

        val manager = context.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager

        manager.createNotificationChannel(channel)
    }

    fun showReminder(
        context: Context,
        streakDays: Int,
        lastVisitDate: String?
    ): Boolean {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            return false
        }

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }

        val launchIntent = context.packageManager
            .getLaunchIntentForPackage(context.packageName)
            ?: return false

        val pendingIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val todayCalendar = Calendar.getInstance()
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT)
            .format(todayCalendar.time)

        val yesterdayCalendar = todayCalendar.clone() as Calendar
        yesterdayCalendar.add(Calendar.DAY_OF_YEAR, -1)

        val yesterday = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT)
            .format(yesterdayCalendar.time)

        val activeStreak = if (
            lastVisitDate == today || lastVisitDate == yesterday
        ) {
            streakDays
        } else {
            0
        }

        val dayOfMonth = todayCalendar.get(Calendar.DAY_OF_MONTH)
        val isAdventPeriod =
            todayCalendar.get(Calendar.MONTH) == Calendar.DECEMBER &&
                    dayOfMonth in 1..24

        val contentText = buildString {
            if (isAdventPeriod) {
                append("Сегодня тебя ждёт окошко №$dayOfMonth! 🎁")
            } else {
                append("Твоё маленькое рождественское приключение ждёт тебя.")
            }

            when {
                activeStreak > 0 && lastVisitDate == today -> {
                    append(" Ты уже заглянула сегодня — серия: $activeStreak дн. 🔥")
                }

                activeStreak > 0 -> {
                    append(" Не прерывай серию: $activeStreak дн. подряд! 🔥")
                }
            }
        }

        val banner = BitmapFactory.decodeResource(
            context.resources,
            R.drawable.advent_notification_banner
        )

        val largeIcon = drawableToBitmap(
            ContextCompat.getDrawable(
                context,
                R.drawable.ic_advent_large_icon
            )
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_advent_notification)
            .setLargeIcon(largeIcon)
            .setContentTitle("Пора открыть адвент-календарь! 🎄")
            .setContentText(contentText)
            .setStyle(
                NotificationCompat.BigPictureStyle()
                    .bigPicture(banner)
                    .bigLargeIcon(largeIcon)
            )
            .setColor(Color.rgb(212, 175, 55))
            .setSubText("Christmas Coding Challenge")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return try {
            NotificationManagerCompat.from(context)
                .notify(NOTIFICATION_ID, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    private fun drawableToBitmap(drawable: Drawable?): Bitmap? {
        drawable ?: return null

        val width = drawable.intrinsicWidth.coerceAtLeast(1)
        val height = drawable.intrinsicHeight.coerceAtLeast(1)

        return Bitmap.createBitmap(
            width,
            height,
            Bitmap.Config.ARGB_8888
        ).also { bitmap ->
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
        }
    }
}
